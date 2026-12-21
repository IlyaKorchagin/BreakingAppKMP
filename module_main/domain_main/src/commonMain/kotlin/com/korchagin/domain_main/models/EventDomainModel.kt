package com.korchagin.domain_main.models

import com.korchagin.data.models.EventEntry
import com.korchagin.module_common.Gender

data class EventDomainModel(
    val id: String,
    val title: String,
    val data: String,
    val regUrl: String,
    val participants: Map<String, EventParticipantsDomain> = emptyMap(),
    val currentSelectionGroup: Int,
    val currentPairIndex: Int,
    val currentRound: String,
    val battleRoundsConfig: Map<String, Int>,
    val currentBattleRound: Int,
    val firstBattleRound: String,
    val protocolUrls: Map<String, String>,
    val nominationConfig: Map<String, NominationConfigDomain>,
    val currentNominationId: String
) {
    data class NominationConfigDomain(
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

fun EventEntry.NominationConfigEntry.toDomain() =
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

fun EventDomainModel.NominationConfigDomain.toData() =
    EventEntry.NominationConfigEntry(
        title = title,
        minAge = minAge,
        maxAge = maxAge,
        gender = gender,
        firstBattleRound = firstBattleRound,
        battleRoundsConfig = battleRoundsConfig,
        judgesCount = judgesCount,
        judges = judges
    )


fun EventEntry.toEventDomainModel() = EventDomainModel(
    id = id,
    title = title,
    data = data,
    regUrl = regUrl,
    participants = participants.mapValues { it.value.toEventParticipantsDomain() },
    currentSelectionGroup = currentSelectionGroup,
    currentPairIndex = currentPairIndex,
    currentRound = currentRound,
    protocolUrls = protocolUrls,
    battleRoundsConfig = battleRoundsConfig,
    firstBattleRound = firstBattleRound,
    currentBattleRound = currentBattleRound,
    nominationConfig = nominationConfig.mapValues {
        it.value.toDomain()
    },
    currentNominationId = currentNominationId

)

fun EventDomainModel.toEventDataModel() = EventEntry(
    id = id,
    title = title,
    data = data,
    regUrl = regUrl,
    participants = participants.mapValues { it.value.toEventParticipantsEntry() },
    currentSelectionGroup = currentSelectionGroup,
    currentPairIndex = currentPairIndex,
    currentRound = currentRound,
    battleRoundsConfig = battleRoundsConfig,
    currentBattleRound = currentBattleRound,
    firstBattleRound = firstBattleRound,
    protocolUrls = protocolUrls,
    nominationConfig = nominationConfig.mapValues {
        it.value.toData()
    },
    currentNominationId = currentNominationId
)

