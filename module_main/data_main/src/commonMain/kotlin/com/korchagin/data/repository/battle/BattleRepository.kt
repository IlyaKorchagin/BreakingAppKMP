package com.korchagin.data.repository.battle

import com.korchagin.data.models.EventEntry
import com.korchagin.data.models.EventParticipantsEntry
import com.korchagin.data.models.JudgeEntry

interface BattleRepository {
    suspend fun sendBattleProtocol(
        participants: List<EventParticipantsEntry>,
        event: EventEntry,
        judges: List<JudgeEntry>
    ): String?

    suspend fun setBattlePoints(
        eventId: String,
        usersList: List<String>,
        judgeId: String,
        pointsList: List<Int>,
        round: String,
        danceRound: Int
    )

    suspend fun setBattlePosition(
        eventId: String,
        usersList: List<String>,
        battlePositions: List<Int>
    )

    suspend fun setCurrentBattleRound(
        eventId: String,
        danceRound: Int
    )

    suspend fun setCurrentRound(eventId: String, round: String)
    suspend fun setCurrentPairIndex(eventId: String, pairIndex: Int)
}