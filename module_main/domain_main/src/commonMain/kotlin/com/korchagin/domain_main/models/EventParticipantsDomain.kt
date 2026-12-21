package com.korchagin.domain_main.models

import com.korchagin.data.models.EventParticipantsEntry
import com.korchagin.module_common.Gender

data class EventParticipantsDomain(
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
    val battlePoints: Map<String, Map<String, Map<String, Int>>>, // round -> judgeId -> points
    var battlePosition: Int,
    val nominationId: String
)

fun EventParticipantsEntry.toEventParticipantsDomain() = EventParticipantsDomain(
    timestamp = timestamp,
    userId = user_id,
    name = name,
    avatar = avatar,
    born = born,
    gender = gender,
    email = phone,
    eventId = event_id,
    selectionOrder = selectionOrder,
    selectionPoints = selectionPoints,
    battlePoints = battlePoints,
    battlePosition = battlePosition,
    nominationId = nominationId
)

fun EventParticipantsDomain.toEventParticipantsEntry() = EventParticipantsEntry(
    timestamp = timestamp,
    user_id = userId,
    name = name,
    avatar = avatar,
    born = born,
    gender = gender,
    phone = email,
    event_id = eventId,
    selectionOrder = selectionOrder,
    selectionPoints = selectionPoints,
    battlePoints = battlePoints,
    battlePosition = battlePosition,
    nominationId = nominationId
)


