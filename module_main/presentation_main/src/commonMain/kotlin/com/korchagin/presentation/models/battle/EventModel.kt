package com.korchagin.presentation.models.battle

import com.korchagin.domain_main.models.EventDomainModel
import com.korchagin.module_common.Gender


data class EventModel(
    val id: String,
    val title: String,
    val data: String ,
    val regUrl: String,
    val participants: Map<String,EventParticipants>,
    val currentSelectionGroup: Int,
    val currentPairIndex: Int,
    val currentRound: String,
    val battleRoundsConfig: Map<String, Int>,
    val currentBattleRound: Int,
    val firstBattleRound: String,
    val protocolUrls: Map<String, String>,
    val nominationConfig: Map<String, NominationConfig>,
    val currentNominationId: String
){

data class NominationConfig(
    val title: String,
    val minAge: Int,
    val maxAge: Int,
    val gender: Gender?,
    val firstBattleRound: String,
    val battleRoundsConfig: Map<String, Int>,
    val judgesCount: Int,
    val judges: Map<String, Boolean>
)
}

fun EventDomainModel.NominationConfigDomain.toPresent() =
    EventModel.NominationConfig(
        title = title,
        minAge = minAge,
        maxAge = maxAge,
        gender = gender,
        firstBattleRound = firstBattleRound,
        battleRoundsConfig = battleRoundsConfig,
        judgesCount = judgesCount,
        judges = judges
    )

fun EventModel.NominationConfig.toDomain() =
    EventDomainModel.NominationConfigDomain(
        title = title,
        minAge = minAge,
        maxAge = maxAge,
        gender = gender,
        firstBattleRound = firstBattleRound,
        battleRoundsConfig = battleRoundsConfig,
        judgesCount = judgesCount,
        judges = judges
    )



fun EventDomainModel.toEventModel() = EventModel(
    id = id,
    title = title,
    data = data,
    regUrl = regUrl,
    participants = participants.mapValues { it.value.toEventParticipants() },
    currentSelectionGroup = currentSelectionGroup,
    currentPairIndex = currentPairIndex,
    currentRound = currentRound,
    battleRoundsConfig = battleRoundsConfig,
    currentBattleRound = currentBattleRound,
    firstBattleRound = firstBattleRound,
    protocolUrls = protocolUrls,
    nominationConfig = nominationConfig.mapValues {
        it.value.toPresent()
    },
    currentNominationId = currentNominationId
)

fun EventModel.toEventDomainModel() = EventDomainModel(
    id = id,
    title = title,
    data = data,
    regUrl = regUrl,
    participants = participants.mapValues { it.value.toEventParticipantsDomain() },
    currentSelectionGroup = currentSelectionGroup,
    currentPairIndex = currentPairIndex,
    currentRound = currentRound,
    battleRoundsConfig = battleRoundsConfig,
    currentBattleRound = currentBattleRound,
    firstBattleRound = firstBattleRound,
    protocolUrls = protocolUrls,
    nominationConfig = nominationConfig.mapValues {
        it.value.toDomain()
    },
    currentNominationId = currentNominationId
)
