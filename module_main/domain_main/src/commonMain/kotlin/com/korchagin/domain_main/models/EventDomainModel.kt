package com.korchagin.domain_main.models

import com.korchagin.data.models.EventEntry


data class EventDomainModel(
    val id: String,
    val title: String,
    val data: String,
    val regUrl: String,
    val judgesCount: Int,
    val participants: Map<String, EventParticipantsDomain> = emptyMap(),
    val judges: Map<String, Boolean> = emptyMap(),
    val currentSelectionGroup: Int,
    val currentPairIndex: Int,
    val currentRound: String,
    val protocolUrl: String
)

fun EventEntry.toEventDomainModel() = EventDomainModel(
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

fun EventDomainModel.toEventDataModel() = EventEntry(
    id = id,
    title = title,
    data = data,
    regUrl = regUrl,
    participants = participants.mapValues { it.value.toEventParticipantsEntry() },
    judges = judges,
    currentSelectionGroup = currentSelectionGroup,
    currentPairIndex = currentPairIndex,
    judgesCount = judgesCount,
    currentRound = currentRound,
    protocolUrl = protocolUrl
)