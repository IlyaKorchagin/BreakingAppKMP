package com.korchagin.data.models

import com.korchagin.module_common.Gender
import com.korchagin.module_common.NominationType
import kotlinx.serialization.Serializable

@Serializable
data class EventEntry(
    val id: String,
    val title: String,
    val data: String,
    val regUrl: String,

    val participants: Map<String, EventParticipantsEntry> = emptyMap(),

    val currentSelectionGroup: Int = 0,
    val currentPairIndex: Int = 0,
    val currentRound: String = "SELECTION",

    val battleRoundsConfig: Map<String, Int> = emptyMap(),
    val currentBattleRound: Int = 1,

    val firstBattleRound: String = "",
    val protocolUrls: Map<String, String> = emptyMap(),

    val nominationConfig: Map<String, NominationConfigEntry> = emptyMap(),
    val currentNominationId: String = ""
) {
    @Serializable
    data class NominationConfigEntry(
        val id: String = "",
        val title: String = "",
        val minAge: Int = 0,
        val maxAge: Int = 99,
        val type: NominationType = NominationType.INDIVIDUAL,
        val teamSize: Int = 0,
        val gender: Gender? = null,
        val firstBattleRound: String = "TOP8",
        val battleRoundsConfig: Map<String, Int> = emptyMap(),
        val judgesCount: Int = 0,
        val judges: Map<String, Boolean> = emptyMap()
    )
}
