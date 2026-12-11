package com.korchagin.data.repository.events

import com.korchagin.data.models.EventEntry
import com.korchagin.data.models.EventParticipantsEntry
import com.korchagin.data.models.UserEntry
import com.korchagin.data.utils.toLocalDateOrNull
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

class EventRepositoryImpl(
    private val client: HttpClient
) : EventRepository {

    private val eventsDB by lazy {
        Firebase.database.reference("Events")
    }

    private val today = Clock.System.todayIn(TimeZone.currentSystemDefault())

    override fun getEvents(): Flow<List<EventEntry>> = channelFlow {
        eventsDB.valueEvents.collect { snapshot ->

            val events = snapshot.children.mapNotNull { eventSnapshot ->
                try {
                    // Читаем основные поля события
                    val event = eventSnapshot.value<EventEntry>()

                    // Отдельно читаем участников
                    val participants = eventSnapshot
                        .child("participants")
                        .children
                        .associate { participantSnapshot ->

                            val participant =
                                participantSnapshot.value<EventParticipantsEntry>()

                            // Восстанавливаем selectionPoints
                            val selectionPoints = participantSnapshot
                                .child("selectionPoints")
                                .children
                                .mapNotNull { pointSnapshot ->
                                    val judgeId = pointSnapshot.key
                                        ?: return@mapNotNull null

                                    val point = pointSnapshot.value
                                        ?.toString()
                                        ?.toDoubleOrNull()
                                        ?: return@mapNotNull null

                                    judgeId to point
                                }
                                .toMap()

                            // Восстанавливаем battlePoints
                            val battlePoints = participantSnapshot
                                .child("battlePoints")
                                .children
                                .mapNotNull { roundSnapshot ->
                                    val roundName = roundSnapshot.key
                                        ?: return@mapNotNull null

                                    val scores = roundSnapshot.children
                                        .mapNotNull { scoreSnapshot ->
                                            val judgeId = scoreSnapshot.key
                                                ?: return@mapNotNull null

                                            val score = scoreSnapshot.value
                                                ?.toString()
                                                ?.toDoubleOrNull()
                                                ?.toInt()
                                                ?: return@mapNotNull null

                                            judgeId to score
                                        }
                                        .toMap()

                                    roundName to scores
                                }
                                .toMap()

                            participantSnapshot.key!! to participant.copy(
                                selectionPoints = selectionPoints,
                                battlePoints = battlePoints
                            )
                        }

                    // Подставляем восстановленных участников в событие
                    event.copy(participants = participants)

                } catch (e: Exception) {
                    println(
                        "Ошибка чтения события ${eventSnapshot.key}: ${e.message}"
                    )
                    null
                }
            }.filter { event ->
                val eventDate = event.data.toLocalDateOrNull()
                eventDate != null && eventDate >= today
            }

            // Отладочная информация
            events.forEach { event ->
                println("========== EVENT DEBUG ==========")
                println("EVENT: ${event.title}")

                event.participants.forEach { (id, participant) ->
                    println("PARTICIPANT: $id")
                    println("SELECTION POINTS: ${participant.selectionPoints}")
                    println("BATTLE POINTS: ${participant.battlePoints}")
                }

                println("=================================")
            }

            println("Log: repo events - $events")

            send(events)
        }
    }

    private suspend fun getNextSelectionOrder(event: EventEntry): Int {
        val orderRef = eventsDB
            .child(event.title)
            .child("nextSelectionOrder")

        val snapshot = orderRef.valueEvents.first()
        val currentOrder = snapshot.value?.toString()?.toIntOrNull() ?: 1

        orderRef.setValue(currentOrder + 1)

        return currentOrder
    }

    override suspend fun registerToEvent(
        pupil: UserEntry,
        event: EventEntry
    ): Boolean {
        return try {
            val eventRef = eventsDB.child(event.title)
                .child("participants")
                .child(pupil.id)

            println("REGISTER 1: start")
            println("REGISTER 2: path = Events/${event.title}/participants/${pupil.id}")

            val snapshot = eventRef.valueEvents.first()

            if (snapshot.children.toList().isNotEmpty()) {
                println("REGISTER: already registered")
                return false
            }

            val selectionOrder = getNextSelectionOrder(event)
            println("REGISTER 3: selectionOrder = $selectionOrder")

            val participant = EventParticipantsEntry(
                user_id = pupil.id,
                name = pupil.name,
                avatar = pupil.avatar,
                event_id = event.id,
                phone = pupil.email,
                timestamp = "",
                selectionOrder = selectionOrder,
                battlePoints = emptyMap(),
                selectionPoints = emptyMap(),
                battlePosition = 0
            )

            val payload = mapOf(
                "user_id" to pupil.id,
                "name" to pupil.name,
                "phone" to pupil.email,
                "event_id" to event.id,
                "action" to "register"
            )

            println("REGISTER 4: sending HTTP request")
            println("REGISTER URL: ${event.regUrl}/api/register")

            val responseText = try {
                client.post("${event.regUrl}/api/register") {
                    contentType(ContentType.Application.Json)
                    header("Accept", "*/*")
                    setBody(payload)
                }.body<String>()
            } catch (e: Exception) {
                println("HTTP ERROR: ${e::class.simpleName}")
                println("HTTP ERROR MESSAGE: ${e.message}")
                e.printStackTrace()
                return false
            }

            println("REGISTER 5: HTTP response = $responseText")

            eventRef.setValue(participant)

            println("REGISTER 6: Firebase setValue completed")

            true
        } catch (e: Exception) {
            println("REGISTER ERROR: ${e::class.simpleName}: ${e.message}")
            e.printStackTrace()
            false
        }
    }


    override suspend fun unregisterFromEvent(
        pupil: UserEntry,
        event: EventEntry
    ): Boolean {
        return try {
            val participantsRef = eventsDB
                .child(event.title)
                .child("participants")

            val eventRef = participantsRef.child(pupil.id)

            println("UNREGISTER 1: start")
            println("UNREGISTER PATH: Events/${event.title}/participants/${pupil.id}")

            val snapshot = eventRef.valueEvents.first()

            println("UNREGISTER 2: children = ${snapshot.children.toList().size}")

            if (snapshot.children.toList().isEmpty()) {
                println("⚠ Пользователь не был зарегистрирован")
                return false
            }

            val participant = snapshot.value<EventParticipantsEntry>()
            val removedOrder = participant.selectionOrder

            println("UNREGISTER 3: removing participant")

            eventRef.removeValue()

            println("UNREGISTER 4: removeValue completed")

            val checkSnapshot = eventRef.valueEvents.first()

            println(
                "UNREGISTER 5: still exists = " +
                        checkSnapshot.children.toList().isNotEmpty()
            )

            val participantsSnapshot = participantsRef.valueEvents.first()

            participantsSnapshot.children.forEach { child ->
                val user = child.value<EventParticipantsEntry>()

                if (user.selectionOrder > removedOrder) {
                    participantsRef
                        .child(child.key!!)
                        .child("selectionOrder")
                        .setValue(user.selectionOrder - 1)
                }
            }

            println("🗑 Пользователь ${pupil.name} удалён")

            true
        } catch (e: Exception) {
            println("UNREGISTER ERROR: ${e::class.simpleName}: ${e.message}")
            e.printStackTrace()
            false
        }
    }



    override suspend fun setProtocolUrl(
        eventId: String,
        protocolUrl: String
    ) {
        eventsDB
            .child(eventId)
            .child("protocolUrl")
            .setValue(protocolUrl)
    }
}