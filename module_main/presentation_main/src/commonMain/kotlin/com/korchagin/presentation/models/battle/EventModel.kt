package com.korchagin.presentation.models.battle

import com.korchagin.domain_main.models.EventDomainModel


data class EventModel(
    val id: String,
    val title: String,
    val data: String ,
    val regUrl: String,
    val judgesCount: Int,
    val participants: Map<String,EventParticipants> ,
    val judges: Map<String, Boolean>,
    val currentSelectionGroup: Int,
    val currentPairIndex: Int,
    val currentRound: String,
    val protocolUrl: String
)

fun EventDomainModel.toEventModel() = EventModel(
    id = id,
    title = title,
    data = data,
    regUrl = regUrl,
    participants = participants.mapValues { it.value.toEventParticipants() },
    judges = judges.toMap(),
    judgesCount = judgesCount,
    currentSelectionGroup = currentSelectionGroup,
    currentPairIndex = currentPairIndex,
    currentRound = currentRound,
    protocolUrl = protocolUrl
)

fun EventModel.toEventDomainModel() = EventDomainModel(
    id = id,
    title = title,
    data = data,
    regUrl = regUrl,
    participants = participants.mapValues { it.value.toEventParticipantsDomain() },
    judges = judges,
    judgesCount = judgesCount,
    currentSelectionGroup = currentSelectionGroup,
    currentPairIndex = currentPairIndex,
    currentRound = currentRound,
    protocolUrl = protocolUrl
)
