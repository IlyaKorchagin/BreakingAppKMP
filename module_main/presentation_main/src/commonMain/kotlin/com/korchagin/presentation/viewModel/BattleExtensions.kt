package com.korchagin.presentation.viewModel

import com.korchagin.presentation.models.battle.EventModel

fun EventModel.getNominationJudgeIds(): Set<String> {
    val nomination = nominationConfig[currentNominationId]
        ?: return emptySet()

    return nomination.judges
        .filterValues { it }
        .keys
        .map { it.removePrefix("judge_") }
        .toSet()
}