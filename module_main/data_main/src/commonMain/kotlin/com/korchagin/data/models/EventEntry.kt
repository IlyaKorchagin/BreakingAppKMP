package com.korchagin.data.models

import kotlinx.serialization.Serializable

@Serializable
data class EventEntry(
    val id: String,
    val title: String,
    val data: String,
    val regUrl: String,
    val judgesCount: Int,
    val participants: Map<String, EventParticipantsEntry> = emptyMap(),
    val judges: Map<String, Boolean> = emptyMap(),
    val currentSelectionGroup: Int = 0,
    val currentPairIndex: Int,
    val currentRound: String,
    val protocolUrl: String = ""
)
