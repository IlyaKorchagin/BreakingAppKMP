package com.korchagin.data.repository.battle

import com.korchagin.data.models.EventEntry
import com.korchagin.data.models.EventParticipantsEntry
import com.korchagin.data.models.JudgeEntry
import com.korchagin.data.models.ProtocolResponse
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

class BattleRepositoryImpl(
    private val client: HttpClient
) : BattleRepository {

    private val eventsDB by lazy {
        Firebase.database.reference("Events")
    }

    override suspend fun sendBattleProtocol(
        participants: List<EventParticipantsEntry>,
        event: EventEntry,
        judges: List<JudgeEntry>
    ): String? {
        try {
            if (participants.isEmpty()) {
                println("PROTOCOL ERROR: No participants")
                return null
            }

            if (event.currentNominationId.isBlank()) {
                println("PROTOCOL ERROR: Current nomination ID is empty")
                return null
            }

            val nominationParticipants = participants.filter {
                it.nominationId == event.currentNominationId
            }

            if (nominationParticipants.isEmpty()) {
                println("PROTOCOL ERROR: No participants in nomination ${event.currentNominationId}")
                return null
            }

            val judgesById = judges.associateBy {
                it.id.removePrefix("judge_")
            }

            fun getJudgeNick(judgeId: String): String {
                val judge = judgesById[judgeId.removePrefix("judge_")]

                return judge?.nick
                    ?.takeIf { it.isNotBlank() }
                    ?: judge?.name
                        ?.takeIf { it.isNotBlank() }
                    ?: judgeId
            }

            val payload = buildJsonObject {
                put("event_id", event.id)
                put("event_name", event.title)

                // Поля номинации на верхнем уровне JSON
                put("nomination_id", event.currentNominationId)
                put("nomination_name", event.currentNominationId) // Временно, пока не подключили настоящее название

                putJsonArray("participants") {
                    nominationParticipants.forEach { participant ->
                        add(buildJsonObject {
                            put("name", participant.name)
                            put("battle_position", participant.battlePosition)
                            put(
                                "selection_total",
                                participant.selectionPoints.values
                                    .sum()
                                    .roundToOneDecimal()
                            )

                            putJsonObject("selection_points") {
                                participant.selectionPoints.forEach {
                                        (judgeId, points) ->
                                    put(
                                        getJudgeNick(judgeId),
                                        points.roundToOneDecimal()
                                    )
                                }
                            }

                            putJsonObject("rounds") {
                                participant.battlePoints.forEach { (round, danceRounds) ->

                                    putJsonObject(round) {
                                        putJsonObject("dance_rounds") {
                                            danceRounds.forEach { (danceRound, judgeScores) ->

                                                putJsonObject(danceRound) {
                                                    put("total", judgeScores.values.sum())

                                                    putJsonObject("judges") {
                                                        judgeScores.forEach { (judgeId, points) ->
                                                            put(
                                                                getJudgeNick(judgeId),
                                                                points
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        })
                    }
                }
            }

            val url = event.regUrl.trimEnd('/')

            println("PROTOCOL EVENT: ${event.title}")
            println("PROTOCOL REG URL: ${event.regUrl}")
            println("PROTOCOL REQUEST URL: $url")
            println("PROTOCOL PAYLOAD: $payload")

            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                header("Accept", "application/json")
                setBody(payload)

                onUpload { bytesSentTotal, contentLength ->
                    println(
                        "LOG: sent protocol: $bytesSentTotal / $contentLength"
                    )
                }
            }

            val responseText = response.body<String>()

            println("PROTOCOL HTTP STATUS: ${response.status}")
            println("PROTOCOL RESPONSE: $responseText")

            println("Google script response = $responseText")

            if (!response.status.isSuccess()) {
                error("HTTP error: ${response.status}")
            }

            val result = Json {
                ignoreUnknownKeys = true
            }.decodeFromString<ProtocolResponse>(responseText)

            if (result.status != "ok") {
                error("Protocol error: ${result.message}")
            }

            val protocolUrl = result.spreadsheetUrl

            if (protocolUrl.isNullOrBlank()) {
                error("Google Sheets URL is empty")
            }

            println("PROTOCOL CREATED: $protocolUrl")

            return protocolUrl

        } catch (e: Exception) {
            println("Ошибка при записи протокола: ${e.message}")
            return null
        }
    }
    override suspend fun setBattlePoints(
        eventId: String,
        usersList: List<String>,
        judgeId: String,
        pointsList: List<Int>,
        round: String,
        danceRound: Int
    ) {
        val updates = mutableMapOf<String, Any?>()

        usersList.forEachIndexed { index, userId ->
            updates[
                "$userId/battlePoints/$round/$danceRound/$judgeId"
            ] = pointsList[index]
        }

        if (updates.isNotEmpty()) {
            eventsDB
                .child(eventId)
                .child("participants")
                .updateChildren(updates)
        }
    }

    override suspend fun setBattlePosition(
        eventId: String,
        usersList: List<String>,
        battlePositions: List<Int>
    ) {
        val updates = mutableMapOf<String, Any?>()

        usersList.forEachIndexed { index, userId ->
            updates["$userId/battlePosition"] = battlePositions[index]
        }

        if (updates.isNotEmpty()) {
            eventsDB
                .child(eventId)
                .child("participants")
                .updateChildren(updates)
        }
    }

    override suspend fun setCurrentBattleRound(
        eventId: String,
        danceRound: Int
    ) {
        eventsDB
            .child(eventId)
            .child("currentBattleRound")
            .setValue(danceRound)
    }

    override suspend fun setCurrentRound(
        eventId: String,
        round: String
    ) {
        eventsDB
            .child(eventId)
            .child("currentRound")
            .setValue(round)
    }

    override suspend fun setCurrentPairIndex(
        eventId: String,
        pairIndex: Int
    ) {
        println("set pairIndex - $pairIndex")

        eventsDB
            .child(eventId)
            .child("currentPairIndex")
            .setValue(pairIndex)
    }
}
private fun Double.roundToOneDecimal(): Double {
    return kotlin.math.round(this * 10) / 10.0
}