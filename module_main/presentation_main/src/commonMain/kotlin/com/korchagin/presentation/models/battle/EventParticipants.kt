package com.korchagin.presentation.models.battle

import com.korchagin.domain_main.models.EventParticipantsDomain
import com.korchagin.module_common.Gender

data class EventParticipants(
    val timestamp: String,
    val userId: String,
    val name: String,
    val avatar: String,
    val born: String,
    val gender: Gender,
    val email: String,
    val eventId: String,
    val selectionOrder: Int,
    val selectionPoints: Map<String, Double> = emptyMap(), // judgeId -> points
    val battlePoints: Map<String, Map<String, Map<String, Int>>> = emptyMap(), // bracketStage -> danceRound -> judgeId -> points
    var battlePosition: Int,
    val nominationId: String
)

fun EventParticipantsDomain.toEventParticipants() = EventParticipants(
    timestamp = timestamp,
    userId = userId,
    name = name,
    avatar = avatar,
    born = born,
    gender = gender,
    email = email,
    eventId = eventId,
    selectionOrder = selectionOrder,
    selectionPoints = selectionPoints.toMap(),
    battlePoints = battlePoints.toMap(),
    battlePosition = battlePosition,
    nominationId = nominationId
)

fun EventParticipants.toEventParticipantsDomain() = EventParticipantsDomain(
    timestamp = timestamp,
    userId = userId,
    name = name,
    avatar = avatar,
    born = born,
    gender = gender,
    email = email,
    eventId = eventId,
    selectionOrder = selectionOrder,
    selectionPoints = selectionPoints,
    battlePoints = battlePoints,
    battlePosition = battlePosition,
    nominationId = nominationId
)

fun EventParticipants.isComplete(
    judges: Set<String>
): Boolean {
    return judges.all { judgeId ->
        (selectionPoints[judgeId] ?: 0.0) > 0.0
    }
}




