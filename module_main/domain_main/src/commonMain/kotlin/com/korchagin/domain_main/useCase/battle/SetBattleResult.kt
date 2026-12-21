package com.korchagin.domain_main.useCase.battle

import com.korchagin.data.repository.battle.BattleRepository


class SetBattleResult(private val repository: BattleRepository) {
    suspend fun setBattleResult(usersList: List<String>, pointsList: List<Int>, eventId: String , judgeId: String, round: String, danceRound: Int) =
        repository.setBattlePoints(
            eventId = eventId,
            usersList = usersList,
            judgeId = judgeId,
            pointsList = pointsList,
            round = round,
            danceRound = danceRound)

    suspend fun setBattlePosition(eventId: String, usersList: List<String>, battlePositions: List<Int>) =
        repository.setBattlePosition(eventId, usersList, battlePositions)
}