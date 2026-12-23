package com.korchagin.presentation.viewModel.coordinators

import com.korchagin.domain_main.EventUseCases
import com.korchagin.domain_main.JudgeUseCases
import com.korchagin.presentation.models.JudgeModel
import com.korchagin.presentation.models.PupilModel
import com.korchagin.presentation.models.battle.EventModel
import com.korchagin.presentation.models.battle.toEventDomainModel
import com.korchagin.presentation.models.toJudgeDomainModel
import com.korchagin.presentation.models.toPupilDomainModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EventRegistrationCoordinator(
    private val eventsUseCases: EventUseCases,
    private val judgesUseCases: JudgeUseCases,
    private val currentPupil: StateFlow<PupilModel?>,
    private val scope: CoroutineScope
) {

    fun registerToEvent(event: EventModel) {
        scope.launch {
            currentPupil.value?.let { pupil ->
                eventsUseCases.registerToEvent.registerToEvent(
                    pupil.toPupilDomainModel(),
                    event.toEventDomainModel()
                )
            }
        }
    }

    fun unregisterToEvent(event: EventModel) {
        scope.launch {
            currentPupil.value?.let { pupil ->
                eventsUseCases.unregisterFromEvent.unregisterFromEvent(
                    pupil.toPupilDomainModel(),
                    event.toEventDomainModel()
                )
            }
        }
    }

    fun registerJudgeToEvent(
        event: EventModel,
        judge: JudgeModel
    ) {
        scope.launch {
            judgesUseCases.registerJudgeToEvent.registerJudgeToEvent(
                judge.toJudgeDomainModel(),
                event.toEventDomainModel()
            )
        }
    }

    fun unregisterJudgeFromEvent(
        event: EventModel,
        judge: JudgeModel
    ) {
        scope.launch {
            judgesUseCases.unregisterJudgeToEvent.unregisterJudgeToEvent(
                judge.toJudgeDomainModel(),
                event.toEventDomainModel()
            )
        }
    }
}