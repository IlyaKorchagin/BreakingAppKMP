package com.korchagin.presentation.viewModel.controllers

import com.korchagin.domain_main.SelectionUseCases
import com.korchagin.presentation.models.JudgeModel
import com.korchagin.presentation.models.battle.EventModel
import com.korchagin.presentation.models.battle.EventParticipants
import com.korchagin.presentation.models.battle.isComplete
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SelectionController(
    private val selectionUseCase: SelectionUseCases,
    private val eventsController: EventsController,
    private val currentEventId: StateFlow<String?>,
    private val selectedJudge: StateFlow<JudgeModel?>,
    private val scope: CoroutineScope
) {

    private val events = eventsController.events

    // Текущее событие
    private val currentEventFlow: Flow<EventModel?> = combine(
        events,
        currentEventId
    ) { eventList, currentId ->
        eventList.firstOrNull { it.id == currentId }
            ?: eventList.firstOrNull()
    }

    val currentEvent = combine(
        events,
        currentEventId
    ) { eventList, currentId ->
        eventList.firstOrNull { it.id == currentId }
    }.distinctUntilChanged()

    // Участники только текущей номинации
    private fun getNominationParticipants(
        event: EventModel?
    ): List<EventParticipants> {
        if (event == null || event.currentNominationId.isBlank()) {
            return emptyList()
        }

        return event.participants.values
            .filter { it.nominationId == event.currentNominationId }
            .sortedBy { it.selectionOrder }
    }

    // Участники текущего события
    val currentEventParticipants: StateFlow<List<EventParticipants>> =
        currentEventFlow
            .map { event -> getNominationParticipants(event) }
            .stateIn(
                scope = scope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList()
            )

    val currentSelectionGroup =
        currentEvent
            .map { event ->
                val participants = getNominationParticipants(event)
                val groupNumber = event?.currentSelectionGroup ?: 0

                participants
                    .chunked(4)
                    .getOrNull(groupNumber)
                    ?: emptyList()
            }

    // Все группы отбора
    val allSelectionGroups =
        currentEvent
            .map { event ->
                getNominationParticipants(event)
                    .chunked(4)
            }

    // Последняя ли группа
    val isLastSelectionGroup =
        currentEvent.map { event ->
            if (event == null) {
                false
            } else {
                val totalGroups =
                    (getNominationParticipants(event).size + 3) / 4

                totalGroups > 0 &&
                        event.currentSelectionGroup >= totalGroups - 1
            }
        }

    // Завершён ли весь отбор
    val isSelectionComplete = currentEvent
        .map { event ->
            if (event == null) {
                println("❌ SELECTION: currentEvent == null")
                return@map false
            }

            val judgeIds = getNominationJudgeIds(event)

            println("========== SELECTION DEBUG ==========")
            println("Event: ${event.title}")
            println("Judges raw: ${event.nominationConfig[event.currentNominationId]?.judges}")
            println("Judge IDs: $judgeIds")
            println("Participants count: ${event.participants.size}")

            val participants = getNominationParticipants(event)

            println("Current nomination: ${event.currentNominationId}")
            println("Nomination participants count: ${participants.size}")

            val result = participants.isNotEmpty() &&
                    participants.all { participant ->
                val complete = participant.isComplete(judgeIds)

                if (!complete) {
                    val missingJudges = judgeIds.filter { judgeId ->
                        val score = participant.selectionPoints[judgeId]
                        score == null || score <= 0.0
                    }

                    println(
                        """
                    ❌ Participant: ${participant.name}
                    User ID: ${participant.userId}
                    Scores: ${participant.selectionPoints}
                    Missing judges: $missingJudges
                    """.trimIndent()
                    )
                }

                complete
            }

            println("SELECTION COMPLETE: $result")
            println("=====================================")

            result
        }
        .distinctUntilChanged()

    // Завершено ли голосование за текущую группу
    val isCurrentSelectionGroupComplete =
        combine(
            currentEvent,
            currentSelectionGroup,
            selectedJudge
        ) { event, group, judge ->

            if (event == null || group.isEmpty() || judge == null) {
                false
            } else {
                group.all { participant ->
                    val updatedParticipant =
                        event.participants[participant.userId]

                    val point = updatedParticipant
                        ?.selectionPoints
                        ?.get(judge.id)

                    point != null && point > 0
                }
            }
        }.distinctUntilChanged()

    // Установка оценки участнику
    fun setSelectionPoints(
        participantId: String,
        point: Float
    ) {
        val judgeId = selectedJudge.value?.id ?: return
        val eventId = currentEventId.value ?: return

        eventsController.updateEvents { eventList ->
            eventList.map { event ->
                if (event.id != eventId) return@map event

                val updatedParticipants =
                    event.participants.toMutableMap()

                val participant =
                    updatedParticipants[participantId]
                        ?: return@map event

                val updatedSelectionPoints =
                    participant.selectionPoints.toMutableMap().apply {
                        put(judgeId, point.toDouble())
                    }

                updatedParticipants[participantId] =
                    participant.copy(
                        selectionPoints = updatedSelectionPoints
                    )

                event.copy(
                    participants = updatedParticipants
                )
            }
        }
    }

    // Переход к следующей группе
    fun nextSelectionGroup() {
        val eventId = currentEventId.value ?: return

        val event = events.value
            .firstOrNull { it.id == eventId }
            ?: return

        val nextGroup = event.currentSelectionGroup + 1

        eventsController.updateEvents { eventList ->
            eventList.map {
                if (it.id == eventId) {
                    it.copy(currentSelectionGroup = nextGroup)
                } else {
                    it
                }
            }
        }

        scope.launch {
            selectionUseCase.setCurrentSelectionGroup
                .setCurrentSelectionGroup(eventId, nextGroup)
        }
    }

    // Отправка результатов отбора
    suspend fun sendSelectionResult(): Boolean {
        val judgeId = selectedJudge.value?.id ?: return false
        val eventId = currentEventId.value ?: return false

        val event = events.value
            .firstOrNull { it.id == eventId }
            ?: return false

        val group = getNominationParticipants(event)
            .chunked(4)
            .getOrNull(event.currentSelectionGroup)
            ?: return false

        if (group.isEmpty()) return false

        // Проверяем, что у каждого участника есть оценка
        if (group.any { (it.selectionPoints[judgeId] ?: 0.0) <= 0.0 }) {
            println("❌ Не все участники группы получили оценки")
            return false
        }

        return try {
            selectionUseCase.setSelectionResult.setSelectionResults(
                usersList = group.map { it.userId },
                pointsList = group.map {
                    it.selectionPoints[judgeId] ?: 0.0
                },
                eventId = eventId,
                judgeId = judgeId
            )

            println("✅ Selection results saved: group=${event.currentSelectionGroup}")
            true
        } catch (e: Exception) {
            println("❌ Failed to save selection results: ${e.message}")
            false
        }
    }

    private fun getNominationJudgeIds(event: EventModel): Set<String> {
        return event.nominationConfig[event.currentNominationId]
            ?.judges
            ?.filterValues { it }
            ?.keys
            ?.map { it.removePrefix("judge_") }
            ?.toSet()
            ?: emptySet()
    }
}
