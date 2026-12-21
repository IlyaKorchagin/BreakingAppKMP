package com.korchagin.data.models

import com.korchagin.module_common.Gender
import kotlinx.serialization.Serializable

@Serializable
data class EventParticipantsEntry(
    val timestamp: String,
    val user_id: String,
    val name: String,
    val avatar: String,
    val born: String,
    val gender: Gender,
    val phone: String,
    val event_id: String,
    val selectionOrder: Int = 0,
    val selectionPoints: Map<String, Double> = emptyMap(), // judgeId -> points
    val battlePoints: Map<String, Map<String, Map<String, Int>>> = emptyMap(),
    val battlePosition: Int = 0,
    val nominationId: String = ""
)


