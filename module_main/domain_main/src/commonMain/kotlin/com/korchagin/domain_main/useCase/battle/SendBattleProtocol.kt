package com.korchagin.domain_main.useCase.battle

import com.korchagin.data.repository.battle.BattleRepository
import com.korchagin.domain_main.models.EventDomainModel
import com.korchagin.domain_main.models.EventParticipantsDomain
import com.korchagin.domain_main.models.JudgeDomainModel
import com.korchagin.domain_main.models.toEventDataModel
import com.korchagin.domain_main.models.toEventParticipantsEntry
import com.korchagin.domain_main.models.toJudgeDataModel


class SendBattleProtocol(private val repository: BattleRepository) {
    suspend fun sendBattleProtocol(participants: List<EventParticipantsDomain>, event: EventDomainModel, judges: List<JudgeDomainModel>) = repository.sendBattleProtocol(participants.map { it.toEventParticipantsEntry()}, event.toEventDataModel(), judges.map{it.toJudgeDataModel()} )
}