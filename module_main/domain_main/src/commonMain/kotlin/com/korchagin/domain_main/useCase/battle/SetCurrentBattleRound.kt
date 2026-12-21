package com.korchagin.domain_main.useCase.battle

import com.korchagin.data.repository.battle.BattleRepository


class SetCurrentBattleRound(private val repository: BattleRepository) {
    suspend fun setCurrentBattleRound(eventId: String, danceRound: Int) =
        repository.setCurrentBattleRound(eventId, danceRound)
}