package com.korchagin.presentation.viewModel.coordinators

import com.korchagin.module_common.Rounds
import com.korchagin.presentation.models.JudgeModel
import com.korchagin.presentation.models.JudgeResult
import com.korchagin.presentation.models.battle.BattlePair
import com.korchagin.presentation.models.battle.EventModel
import com.korchagin.presentation.viewModel.getNominationJudgeIds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class JudgeCoordinator(
    private val judges: StateFlow<List<JudgeModel>>
) {

    private val _selectedJudge = MutableStateFlow<JudgeModel?>(null)

    val selectedJudge: StateFlow<JudgeModel?> =
        _selectedJudge.asStateFlow()

    fun setJudge(judge: JudgeModel?) {
        _selectedJudge.value = judge
    }

    fun isJudgeAssigned(
        event: EventModel,
        judgeId: String
    ): Boolean {
        return judgeId.removePrefix("judge_") in
                event.getNominationJudgeIds()
    }

    fun getJudgeResults(
        pair: BattlePair,
        event: EventModel,
        round: Rounds,
        danceRound: Int
    ): List<JudgeResult> {

        val left = event.participants[pair.left.userId]
            ?: return emptyList()

        val right = event.participants[pair.right.userId]
            ?: return emptyList()

        return event.getNominationJudgeIds().map { judgeId ->

            val normalizedId = judgeId.removePrefix("judge_")

            val leftScore = left.battlePoints[round.name]
                ?.get(danceRound.toString())
                ?.get(normalizedId)

            val rightScore = right.battlePoints[round.name]
                ?.get(danceRound.toString())
                ?.get(normalizedId)

            val isVoted = leftScore != null && rightScore != null

            val winnerId = when {
                !isVoted -> ""
                leftScore > rightScore -> left.userId
                rightScore > leftScore -> right.userId
                else -> ""
            }

            JudgeResult(
                judgeName = getJudgeName(normalizedId),
                winnerId = winnerId,
                isVoted = isVoted
            )
        }
    }

    private fun getJudgeName(judgeId: String): String {
        val normalizedId = judgeId
            .removePrefix("judge_")
            .trim()

        return judges.value.firstOrNull {
            it.id.removePrefix("judge_").trim() == normalizedId
        }?.nick ?: "ID: $normalizedId"
    }
}