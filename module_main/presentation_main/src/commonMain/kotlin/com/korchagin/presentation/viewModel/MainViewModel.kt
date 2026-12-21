package com.korchagin.presentation.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.korchagin.domain_main.AdditionalUseCases
import com.korchagin.domain_main.BattleUseCases
import com.korchagin.domain_main.ElementUseCases
import com.korchagin.domain_main.EventUseCases
import com.korchagin.domain_main.JudgeUseCases
import com.korchagin.domain_main.PupilUseCases
import com.korchagin.domain_main.SelectionUseCases
import com.korchagin.module_common.Rounds
import com.korchagin.presentation.models.BboyModel
import com.korchagin.presentation.models.CoachModel
import com.korchagin.presentation.models.ElementModel
import com.korchagin.presentation.models.HomeUiState
import com.korchagin.presentation.models.JudgeModel
import com.korchagin.presentation.models.JudgeResult
import com.korchagin.presentation.models.PupilModel
import com.korchagin.presentation.models.battle.BattlePair
import com.korchagin.presentation.models.battle.BattleResult
import com.korchagin.presentation.models.battle.EventModel
import com.korchagin.presentation.models.battle.EventParticipants
import com.korchagin.presentation.models.battle.toEventDomainModel
import com.korchagin.presentation.models.battle.toEventParticipantsDomain
import com.korchagin.presentation.models.toCoachModel
import com.korchagin.presentation.models.toJudgeDomainModel
import com.korchagin.presentation.models.toPupilDomainModel
import com.korchagin.presentation.models.toPupilModel
import com.korchagin.presentation.notifications.FcmTokenProvider
import com.korchagin.presentation.viewModel.controllers.BattleController
import com.korchagin.presentation.viewModel.controllers.BboysController
import com.korchagin.presentation.viewModel.controllers.ElementsController
import com.korchagin.presentation.viewModel.controllers.EventsController
import com.korchagin.presentation.viewModel.controllers.JudgesController
import com.korchagin.presentation.viewModel.controllers.PupilsController
import com.korchagin.presentation.viewModel.controllers.SelectionController
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val elementUseCases: ElementUseCases,
    private val judgesUseCases: JudgeUseCases,
    private val pupilUseCases: PupilUseCases,
    private val eventsUseCases: EventUseCases,
    private val selectionUseCases: SelectionUseCases,
    private val battleUseCases: BattleUseCases,
    private val additionalUseCases: AdditionalUseCases,
    private val fcmTokenProvider: FcmTokenProvider,
) : ViewModel() {
    //--- Pupils case --->

    private val pupilsController = PupilsController(
        pupilsUseCases = pupilUseCases,
        scope = viewModelScope
    )

    val pupils = pupilsController.pupils
    val clickedPupil = pupilsController.clickedPupil

    private val _currentPupil = MutableStateFlow<PupilModel?>(null)
    val currentPupil: StateFlow<PupilModel?> = _currentPupil

    fun updateClickedPupil(pupil: PupilModel) {
        pupilsController.updateClickedPupil(pupil)
    }

    fun setClickedPupil(pupil: PupilModel?) {
        pupilsController.setClickedPupil(pupil)
    }

    fun updatePositionsAndSave() {
        pupilsController.updatePositionsAndSave()
    }

    private val _coaches = MutableStateFlow<List<CoachModel>>(emptyList())
    val coaches: StateFlow<List<CoachModel>> = _coaches

    private val judgesController = JudgesController(
        judgeUseCases = judgesUseCases,
        scope = viewModelScope
    )

    val judges = judgesController.judges

    private val _selectedJudge = MutableStateFlow<JudgeModel?>(null)
    var selectedJudge: StateFlow<JudgeModel?> = _selectedJudge

    fun setJudge(judge: JudgeModel?) {
        _selectedJudge.value = judge
    }


    private val elementsController = ElementsController(
        elementUseCases = elementUseCases,
        scope = viewModelScope
    )

    val freezeElements = elementsController.freezeElements
    val powerElements = elementsController.powerElements
    val ofpElements = elementsController.ofpElements
    val stretchElements = elementsController.stretchElements
    val footWorkElements = elementsController.footWorkElements


    fun loadCurrentUser(currentUser: String) {
        viewModelScope.launch {
            pupilUseCases.getPupilById.getAllPupils(currentUser).collect {
                _currentPupil.value = it.toPupilModel()
            }
        }
    }

    fun loadCoachesList() {
        viewModelScope.launch {
            additionalUseCases.getCoaches.getCoaches().collect { coachesList ->
                _coaches.value = coachesList
                    .map { it.toCoachModel() }
            }
        }
    }

    //<--- Pupils case ---


    //--- Hall of Fame case --->

    private val bboysController = BboysController(
        additionalUseCases = additionalUseCases,
        scope = viewModelScope
    )

    val bboysList = bboysController.bboysList
    var bboy by mutableStateOf(BboyModel())
        private set

    fun addBboy(bboy: BboyModel) {
        this.bboy = bboy
    }

    //<--- Hall of Fame case --->


    //--- Battle case --->

    private val eventsController = EventsController(
        eventsUseCase = eventsUseCases,
        scope = viewModelScope
    )

    val events = eventsController.events

    private val _currentEventId = MutableStateFlow<String?>(null)
    val currentEventId = _currentEventId.asStateFlow()

    private val selectionController = SelectionController(
        selectionUseCase = selectionUseCases,
        eventsController = eventsController,
        currentEventId = currentEventId,
        selectedJudge = selectedJudge,
        scope = viewModelScope
    )

    val currentEventParticipants =
        selectionController.currentEventParticipants

    val currentEvent =
        selectionController.currentEvent

    val currentSelectionGroup =
        selectionController.currentSelectionGroup

    val allSelectionGroups =
        selectionController.allSelectionGroups

    val isLastSelectionGroup =
        selectionController.isLastSelectionGroup

    val isSelectionComplete =
        selectionController.isSelectionComplete

    val isCurrentSelectionGroupComplete =
        selectionController.isCurrentSelectionGroupComplete


    fun setSelectionPoints(participantId: String, point: Float) =
        selectionController.setSelectionPoints(participantId, point)

    fun nextSelectionGroup() =
        selectionController.nextSelectionGroup()

    suspend fun sendSelectionResult() =
        selectionController.sendSelectionResult()

    private val battleController = BattleController(
        currentEvent = currentEvent
    )

    val tieBreakParticipants = battleController.tieBreakParticipants
    val tieBreakSlots = battleController.tieBreakSlots

    fun clearTieBreak() {
        battleController.clearTieBreak()
    }

    private val _currentBattleRound
        get() = battleController._currentBattleRound

    val currentBattleRound = battleController.currentBattleRound

    // Пары
    private val _currentRoundPairs
        get() = battleController._currentRoundPairs

    val currentRoundPairs = battleController.currentRoundPairs

    // Раунды
    private val _currentRound
        get() = battleController._currentRound

    val currentRound = battleController.currentRound

    private val _firstRound
        get() = battleController._firstRound

    val firstRound = battleController.firstRound

    // Индекс пары
    private val _currentPairIndex
        get() = battleController._currentPairIndex

    val currentPairIndex = battleController.currentPairIndex

    // Результаты
    private val _battleResults
        get() = battleController._battleResults

    private val littleFinal
        get() = battleController.littleFinal

    // Победитель и финалисты
    private val _winner
        get() = battleController._winner

    val winner = battleController.winner

    private val _littleFinalParticipants
        get() = battleController._littleFinalParticipants

    private val _bigFinalParticipants
        get() = battleController._bigFinalParticipants

    // Оценки
    private val _battlePoints
        get() = battleController._battlePoints

    val isFullBattleRoundComplete =
        battleController.isFullBattleRoundComplete

    val isCurrentBattleComplete =
        battleController.isCurrentBattleComplete

    fun setCurrentEvent(eventId: String) {
        _currentEventId.value = eventId
    }

    private fun getNominationJudgeIds(event: EventModel): Set<String> {
        return event.nominationConfig[event.currentNominationId]
            ?.judges
            ?.filterValues { it }
            ?.keys
            ?.map { it.removePrefix("judge_") }
            ?.toSet()
            ?: emptySet()
    }

    private fun isJudgeAssigned(
        event: EventModel,
        judgeId: String
    ): Boolean {
        return judgeId.removePrefix("judge_") in getNominationJudgeIds(event)
    }


    fun getJudgeResults(
        pair: BattlePair,
        event: EventModel,
        round: Rounds,
        danceRound: Int
    ): List<JudgeResult> {

        val left = event.participants[pair.left.userId]
            ?: return emptyList()

        val right = event.participants[pair.right.userId]
            ?: return emptyList()

        return getNominationJudgeIds(event).map { judgeId ->

            val judgeId = judgeId.removePrefix("judge_")

            val leftScore = left.battlePoints[round.name]
                ?.get(danceRound.toString())
                ?.get(judgeId)

            val rightScore = right.battlePoints[round.name]
                ?.get(danceRound.toString())
                ?.get(judgeId)

            val isVoted = leftScore != null && rightScore != null

            val winnerId = when {
                !isVoted -> ""
                leftScore > rightScore -> left.userId
                rightScore > leftScore -> right.userId
                else -> ""
            }

            JudgeResult(
                judgeName = getJudgeName(judgeId),
                winnerId = winnerId,
                isVoted = isVoted
            )
        }
    }

    suspend fun setCurrentBattleRound(danceRound: Int) {
        val eventId = _currentEventId.value ?: return

        // Сразу обновляем локальное состояние
        _currentBattleRound.value = danceRound

        // Сохраняем в Firebase
        battleUseCases.setCurrentBattleRound.setCurrentBattleRound(
            eventId = eventId,
            danceRound = danceRound
        )
    }


    private fun getJudgeName(judgeId: String): String {
        val normalizedId = judgeId
            .removePrefix("judge_")
            .trim()
        println("judges - ${judges.value}")

        return judges.value.firstOrNull {
            it.id.removePrefix("judge_").trim() == normalizedId
        }?.nick ?: "ID: $normalizedId"
    }


    suspend fun setCurrentRound(round: String) {
        val eventId = _currentEventId.value ?: return

        battleUseCases.setCurrentRound.setCurrentRound(eventId, round)
    }


    val currentPairIndexForUser: Flow<Int> =
        currentEvent
            .map { event ->
                event?.currentPairIndex ?: 0
            }

    fun setBattlePoints(pairId: String, judgeId: String, leftScore: Int, rightScore: Int) {
        _battlePoints.update { current ->
            val pairMap = current[pairId]?.toMutableMap() ?: mutableMapOf()

            // Обновляем баллы для левого участника
            val leftMap = pairMap["left"]?.toMutableMap() ?: mutableMapOf()
            leftMap[judgeId] = leftScore
            pairMap["left"] = leftMap

            // Обновляем баллы для правого участника
            val rightMap = pairMap["right"]?.toMutableMap() ?: mutableMapOf()
            rightMap[judgeId] = rightScore
            pairMap["right"] = rightMap

            current + (pairId to pairMap)
        }
    }

    fun addBattleResult(result: BattleResult) {
        val judgeId = _selectedJudge.value?.id
            ?.removePrefix("judge_")
            ?: return

        val eventId = _currentEventId.value ?: return

        val event = events.value.firstOrNull { it.id == eventId }
            ?: return

        if (!isJudgeAssigned(event, judgeId)) {
            println("ERROR: JUDGE $judgeId IS NOT ASSIGNED TO NOMINATION ${event.currentNominationId}")
            return
        }

        val round = _currentRound.value.name
        val danceRound = _currentBattleRound.value

        if (!littleFinal.value) {
            _battleResults.add(result)
        }

        viewModelScope.launch {

            battleUseCases.setBattleResult.setBattleResult(
                usersList = listOf(
                    result.left.userId,
                    result.right.userId
                ),
                pointsList = listOf(
                    result.leftScore,
                    result.rightScore
                ),
                eventId = eventId,
                judgeId = judgeId,
                round = round,
                danceRound = danceRound
            )


            // Локально обновляем battlePoints
            eventsController.updateEvents { events ->

                events.map { event ->

                    if (event.id != eventId) {
                        return@map event
                    }

                    val updatedParticipants =
                        event.participants.toMutableMap()

                    // LEFT
                    val leftParticipant = updatedParticipants[result.left.userId]

                    if (leftParticipant != null) {

                        val updatedBattlePoints =
                            leftParticipant.battlePoints.toMutableMap()

                        val stagePoints =
                            updatedBattlePoints[round]?.toMutableMap()
                                ?: mutableMapOf()

                        val danceRoundPoints =
                            stagePoints[danceRound.toString()]?.toMutableMap()
                                ?: mutableMapOf()

                        danceRoundPoints[judgeId] = result.leftScore

                        stagePoints[danceRound.toString()] = danceRoundPoints
                        updatedBattlePoints[round] = stagePoints

                        updatedParticipants[result.left.userId] =
                            leftParticipant.copy(
                                battlePoints = updatedBattlePoints
                            )
                    }

// RIGHT
                    val rightParticipant = updatedParticipants[result.right.userId]

                    if (rightParticipant != null) {

                        val updatedBattlePoints =
                            rightParticipant.battlePoints.toMutableMap()

                        val stagePoints =
                            updatedBattlePoints[round]?.toMutableMap()
                                ?: mutableMapOf()

                        val danceRoundPoints =
                            stagePoints[danceRound.toString()]?.toMutableMap()
                                ?: mutableMapOf()

                        danceRoundPoints[judgeId] = result.rightScore

                        stagePoints[danceRound.toString()] = danceRoundPoints
                        updatedBattlePoints[round] = stagePoints

                        updatedParticipants[result.right.userId] =
                            rightParticipant.copy(
                                battlePoints = updatedBattlePoints
                            )
                    }

                    event.copy(
                        participants = updatedParticipants
                    )
                }
            }

            // Локальный battlePoints тоже можно оставить
            setBattlePoints(
                pairId = result.pairId,
                judgeId = judgeId,
                leftScore = result.leftScore,
                rightScore = result.rightScore
            )

            // Проверяем завершение текущего танцевального раунда
            val updatedEvent = currentEvent.first() ?: return@launch

            val judgeIds = getNominationJudgeIds(updatedEvent)

            if (judgeIds.isEmpty()) {
                println("ERROR: NO JUDGES ASSIGNED TO NOMINATION")
                return@launch
            }

            val allJudgesVoted = judgeIds.all { id ->

                val leftScore = if (id == judgeId) {
                    result.leftScore
                } else {
                    updatedEvent.participants[result.left.userId]
                        ?.battlePoints
                        ?.get(round)
                        ?.get(danceRound.toString())
                        ?.get(id)
                }

                val rightScore = if (id == judgeId) {
                    result.rightScore
                } else {
                    updatedEvent.participants[result.right.userId]
                        ?.battlePoints
                        ?.get(round)
                        ?.get(danceRound.toString())
                        ?.get(id)
                }

                leftScore != null && rightScore != null
            }

            if (allJudgesVoted) {
                val configuredRounds = (
                        updatedEvent.nominationConfig
                            [updatedEvent.currentNominationId]
                            ?.battleRoundsConfig
                            ?.get(round)
                            ?: 1
                        ).coerceAtLeast(1)

                println("NOMINATION: ${updatedEvent.currentNominationId}")
                println("ROUND: $round")
                println("CONFIGURED ROUNDS: $configuredRounds")
                println("CURRENT DANCE: $danceRound")


                when {
                    // Переходим к следующему настроенному танцу
                    danceRound < configuredRounds -> {
                        setCurrentBattleRound(danceRound + 1)
                    }

                    // Два танца завершены — проверяем счёт 1:1
                    configuredRounds == 2 && danceRound == 2 -> {
                        fun getDanceWinner(dance: Int): Int {
                            val leftVotes = judgeIds.count { id ->
                                val leftScore = updatedEvent.participants[result.left.userId]
                                    ?.battlePoints?.get(round)
                                    ?.get(dance.toString())
                                    ?.get(id) ?: 0

                                val rightScore = updatedEvent.participants[result.right.userId]
                                    ?.battlePoints?.get(round)
                                    ?.get(dance.toString())
                                    ?.get(id) ?: 0

                                leftScore > rightScore
                            }

                            return if (leftVotes > judgeIds.size / 2) 1 else 2
                        }

                        val firstWinner = getDanceWinner(1)
                        val secondWinner = getDanceWinner(2)

                        println("DANCE 1 WINNER: $firstWinner")
                        println("DANCE 2 WINNER: $secondWinner")

                        if (firstWinner != secondWinner) {
                            println("BATTLE DRAW 1:1 — STARTING TIE-BREAK")
                            setCurrentBattleRound(3)
                        } else {
                            println("BATTLE FINISHED WITHOUT TIE-BREAK")
                        }
                    }

                    else -> {
                        println("BATTLE DANCE ROUNDS COMPLETED: $round")
                    }
                }
            }
        }
    }

    fun setCurrentPairIndex(index: Int) {

        val eventId = _currentEventId.value ?: return

        viewModelScope.launch {
            battleUseCases.setCurrentPairIndex.setCurrentPairIndex(
                eventId = eventId,
                pairIndex = index
            )
        }
    }

    fun nextPair() {
        val nextIndex = _currentPairIndex.value + 1

        if (nextIndex >= _currentRoundPairs.value.size) {
            return
        }

        _currentPairIndex.value = nextIndex

        viewModelScope.launch {
            val eventId = _currentEventId.value ?: return@launch

            battleUseCases.setCurrentPairIndex.setCurrentPairIndex(
                eventId = eventId,
                pairIndex = nextIndex
            )

            _currentBattleRound.value = 1

            battleUseCases.setCurrentBattleRound.setCurrentBattleRound(
                eventId = eventId,
                danceRound = 1
            )
        }
    }

    private val initializedBattleEventIds = mutableSetOf<String>()

    suspend fun setTieBreakScore(
        userId: String,
        score: Int
    ): Boolean {
        if (score !in 0..10) return false

        val event = currentEvent.first() ?: return false

        val judgeId = _selectedJudge.value
            ?.id
            ?.removePrefix("judge_")
            ?: return false

        if (!isJudgeAssigned(event, judgeId)) {
            println("ERROR: JUDGE $judgeId IS NOT ASSIGNED TO CURRENT NOMINATION")
            return false
        }

        return try {
            battleUseCases.setBattleResult.setBattleResult(
                usersList = listOf(userId),
                pointsList = listOf(score),
                eventId = event.id,
                judgeId = judgeId,
                round = Rounds.SELECTION_TIE_BREAK.name,
                danceRound = 1
            )

            eventsController.updateEvents { events ->
                events.map { current ->
                    if (current.id != event.id) return@map current

                    val updatedParticipants =
                        current.participants.toMutableMap()

                    val participant = updatedParticipants[userId]
                        ?: return@map current

                    val updatedPoints =
                        participant.battlePoints.toMutableMap()

                    val stagePoints =
                        updatedPoints[Rounds.SELECTION_TIE_BREAK.name]
                            ?.toMutableMap() ?: mutableMapOf()

                    val judgePoints =
                        stagePoints["1"]?.toMutableMap() ?: mutableMapOf()

                    judgePoints[judgeId] = score
                    stagePoints["1"] = judgePoints
                    updatedPoints[Rounds.SELECTION_TIE_BREAK.name] = stagePoints

                    updatedParticipants[userId] = participant.copy(
                        battlePoints = updatedPoints
                    )

                    current.copy(participants = updatedParticipants)
                }
            }

            true
        } catch (e: Exception) {
            println("TIE-BREAK SAVE ERROR: ${e.message}")
            false
        }
    }



    fun startFirstRound(
        participants: List<EventParticipants>,
        preQualifiedParticipants: List<EventParticipants>? = null,
        onSuccess: (() -> Unit)? = null
    ) {
        val eventId = _currentEventId.value ?: return

        viewModelScope.launch {
            val event = currentEvent.first() ?: return@launch

            if (event.id != eventId) return@launch

            val nominationId = event.currentNominationId

            if (nominationId.isBlank()) {
                println("ERROR: CURRENT NOMINATION ID IS EMPTY")
                return@launch
            }

            val battleInitializationKey = "$eventId:$nominationId"

            if (battleInitializationKey in initializedBattleEventIds) {
                println("BATTLE ALREADY INITIALIZED: $battleInitializationKey")
                return@launch
            }

            // Участники только текущей номинации.
            val nominationParticipants = participants.filter {
                it.nominationId == nominationId
            }

            val nominationPreQualified = preQualifiedParticipants?.filter {
                it.nominationId == nominationId
            }

            println("START FIRST ROUND")
            println("EVENT ID = ${event.id}")
            println("CURRENT NOMINATION = $nominationId")
            println("EVENT CURRENT ROUND = ${event.currentRound}")
            println("ALL PARTICIPANTS = ${participants.size}")
            println("NOMINATION PARTICIPANTS = ${nominationParticipants.size}")

            if (nominationParticipants.size <= 3) {
                println(
                    "NOMINATION NOT STARTED: " +
                            "participants=${nominationParticipants.size}, minimum=5"
                )
                return@launch
            }

            if (
                nominationPreQualified != null &&
                nominationPreQualified.size < 2
            ) {
                println("NOT ENOUGH PRE-QUALIFIED PARTICIPANTS")
                return@launch
            }

            // Первоначальный раунд турнира.
            val firstRound = Rounds.entries.firstOrNull {
                it.name == event.firstBattleRound
            } ?: run {
                println("UNKNOWN FIRST ROUND: ${event.firstBattleRound}")
                return@launch
            }

            if (
                firstRound !in setOf(
                    Rounds.TOP32,
                    Rounds.TOP16,
                    Rounds.TOP8,
                    Rounds.TOP4
                )
            ) {
                println("INVALID FIRST BATTLE ROUND: ${firstRound.name}")
                return@launch
            }

            val qualifiedCount = firstRound.round

            // Определяем, восстанавливаем ли уже начатый турнир.
            val isRestoringExistingBattle =
                event.currentRound.isNotBlank() &&
                        event.currentRound != Rounds.SELECTION.name &&
                        event.currentRound != Rounds.SELECTION_TIE_BREAK.name

            val qualified = if (isRestoringExistingBattle) {

                println("RESTORING EXISTING BATTLE")
                println("SAVED ROUND = ${event.currentRound}")

                val restoredCandidates = nominationParticipants
                    .filter {
                        it.battlePoints.containsKey(firstRound.name)
                    }
                    .sortedByDescending {
                        it.selectionPoints.values.sum()
                    }

                println("RESTORE CANDIDATES:")
                restoredCandidates.forEach {
                    println(
                        "${it.name}: selection=${it.selectionPoints.values.sum()}, " +
                                "battlePoints=${it.battlePoints[firstRound.name]}"
                    )
                }

                if (restoredCandidates.size < qualifiedCount) {
                    println("RESTORE ERROR: NOT ENOUGH QUALIFIED PARTICIPANTS")
                    return@launch
                }

                val restoredQualified = restoredCandidates.take(qualifiedCount)

                println("RESTORED QUALIFIED = ${restoredQualified.size}")
                println("EXPECTED QUALIFIED = $qualifiedCount")
                println("RESTORED PARTICIPANTS = ${restoredQualified.map { it.name }}")

                restoredQualified

            } else if (nominationPreQualified != null) {

                nominationPreQualified

            } else {

                // Обычный отбор по баллам.
                val sortedParticipants = nominationParticipants.sortedByDescending {
                    it.selectionPoints.values.sum()
                }

                val boundaryScore = sortedParticipants
                    .getOrNull(qualifiedCount - 1)
                    ?.selectionPoints
                    ?.values
                    ?.sum()
                    ?: run {
                        println("CANNOT DETERMINE QUALIFICATION BOUNDARY")
                        return@launch
                    }

                val automaticQualified = sortedParticipants.filter {
                    it.selectionPoints.values.sum() > boundaryScore
                }

                val tieBreakParticipants = sortedParticipants.filter {
                    it.selectionPoints.values.sum() == boundaryScore
                }

                val availableSlots =
                    qualifiedCount - automaticQualified.size

                val hasTieBreak =
                    tieBreakParticipants.size > availableSlots

                if (hasTieBreak) {
                    battleController.setTieBreak(
                        participants = tieBreakParticipants,
                        slots = availableSlots,
                        automaticQualified = automaticQualified
                    )

                    println("TIE-BREAK REQUIRED")
                    return@launch
                }

                println("BOUNDARY SCORE = $boundaryScore")
                println("AUTOMATIC QUALIFIED = ${automaticQualified.size}")
                println("TIE-BREAK PARTICIPANTS = ${tieBreakParticipants.size}")
                println("TIE-BREAK SLOTS = $availableSlots")

                automaticQualified + tieBreakParticipants
            }

            if (qualified.size < 2) {
                println("NOT ENOUGH QUALIFIED PARTICIPANTS")
                return@launch
            }

            val firstPairs = createFirstBattlePairs(qualified)

            if (firstPairs.isEmpty()) {
                println("FAILED TO CREATE FIRST ROUND PAIRS")
                return@launch
            }

            println("FIRST ROUND = ${firstRound.name}")
            println("QUALIFIED COUNT = ${qualified.size}")
            println("FIRST PAIRS COUNT = ${firstPairs.size}")
            println("FIRST PAIRS = $firstPairs")

            // Определяем сохранённый раунд.
            val savedRound = if (
                event.currentRound.isBlank() ||
                event.currentRound == Rounds.SELECTION.name
            ) {
                firstRound
            } else {
                Rounds.entries.firstOrNull {
                    it.name == event.currentRound
                } ?: run {
                    println("UNKNOWN SAVED ROUND: ${event.currentRound}")
                    return@launch
                }
            }

            // Восстанавливаем сетку до сохранённого раунда.
            val restored = restoreBattleState(
                event = event,
                firstRound = firstRound,
                firstPairs = firstPairs,
                targetRound = savedRound
            ) ?: run {
                println("FAILED TO RESTORE BATTLE STATE: $savedRound")
                return@launch
            }

            if (restored.pairs.isEmpty()) {
                println("RESTORED PAIRS ARE EMPTY")
                return@launch
            }

            // Обновляем локальное состояние.
            _firstRound.value = firstRound
            _currentRound.value = restored.round
            _currentRoundPairs.value = restored.pairs

            _bigFinalParticipants.value = restored.bigFinalParticipants
            _littleFinalParticipants.value = restored.littleFinalParticipants

            val restoredIndex = event.currentPairIndex.coerceIn(
                0,
                (restored.pairs.size - 1).coerceAtLeast(0)
            )

            _currentPairIndex.value = restoredIndex

            _currentBattleRound.value =
                event.currentBattleRound.coerceAtLeast(1)

            // Сохраняем первый раунд только при новом старте.
            if (
                event.currentRound.isBlank() ||
                event.currentRound == Rounds.SELECTION.name
            ) {
                setCurrentRound(firstRound.name)
                setCurrentPairIndex(0)

                _currentBattleRound.value = 1
                setCurrentBattleRound(1)

                println("SAVED FIRST ROUND TO FIREBASE: ${firstRound.name}")
            }

            initializedBattleEventIds.add(battleInitializationKey)

            if (preQualifiedParticipants != null) {
                clearTieBreak()
                println("TIE-BREAK CLEARED")
            }

            println("BATTLE RESTORED SUCCESSFULLY")
            println("FIRST ROUND = ${firstRound.name}")
            println("CURRENT ROUND = ${restored.round.name}")
            println("NOMINATION = $nominationId")
            println("PAIRS COUNT = ${restored.pairs.size}")
            println("PAIR INDEX = $restoredIndex")
            println("BIG FINAL PARTICIPANTS = ${restored.bigFinalParticipants.size}")
            println("LITTLE FINAL PARTICIPANTS = ${restored.littleFinalParticipants.size}")

            onSuccess?.invoke()
        }
    }


    fun finishTieBreak(onSuccess: () -> Unit) {
        viewModelScope.launch {

            val event = currentEvent.first() ?: return@launch

            val tieParticipants = battleController
                .tieBreakParticipants.value

            val automaticQualified = battleController
                .tieBreakAutomaticQualified.value

            val slots = battleController.tieBreakSlots.value

            if (tieParticipants.isEmpty() || slots <= 0) {
                println("INVALID TIE-BREAK DATA")
                return@launch
            }

            // Берём только назначенных судей.
            val judgeIds = getNominationJudgeIds(event)

            if (judgeIds.isEmpty()) {
                println("NO ASSIGNED JUDGES")
                return@launch
            }

            // Получаем актуальные данные участников из события.

            val scoredParticipants = mutableListOf<Pair<EventParticipants, Int>>()

            for (participant in tieParticipants) {

                val actualParticipant = event.participants[participant.userId]

                if (actualParticipant == null) {
                    println("PARTICIPANT NOT FOUND: ${participant.userId}")
                    return@launch
                }

                val judgeScores = actualParticipant.battlePoints[Rounds.SELECTION_TIE_BREAK.name]
                    ?.get("1")
                    ?: emptyMap()

                val allJudgesVoted = judgeIds.all { judgeId ->
                    judgeScores[judgeId] != null
                }

                if (!allJudgesVoted) {
                    println("NOT ALL JUDGES VOTED: ${participant.name}")
                    return@launch
                }

                val totalScore = judgeIds.sumOf { judgeId ->
                    judgeScores[judgeId] ?: 0
                }

                scoredParticipants.add(actualParticipant to totalScore)
            }

            val sorted = scoredParticipants.sortedByDescending {
                it.second
            }

            if (slots > sorted.size) {
                println("NOT ENOUGH TIE-BREAK PARTICIPANTS")
                return@launch
            }
            // Проверяем ничью на последнем проходном месте.
            val boundaryScore = sorted[slots - 1].second

            val nextScore = sorted
                .getOrNull(slots)
                ?.second

            if (nextScore != null && boundaryScore == nextScore) {
                println("TIE-BREAK RESULT IS STILL TIED")
                println("BOUNDARY SCORE = $boundaryScore")
                println("MANUAL RESOLUTION REQUIRED")
                return@launch
            }

            // Выбираем нужное количество победителей.
            val winners = sorted
                .take(slots)
                .map { it.first }

            val qualified = automaticQualified + winners

            println("TIE-BREAK COMPLETED")
            println("WINNERS = ${winners.map { it.name }}")
            println("QUALIFIED COUNT = ${qualified.size}")

            // Запускаем существующее формирование сетки,
            // пропуская повторный расчёт Selection.
            startFirstRound(
                participants = qualified,
                preQualifiedParticipants = qualified,
                onSuccess = onSuccess
            )
        }
    }


    private fun restoreBattleState(
        event: EventModel,
        firstRound: Rounds,
        firstPairs: List<BattlePair>,
        targetRound: Rounds
    ): RestoredBattleState? {

        var round = firstRound
        var pairs = firstPairs

        var bigFinalParticipants = emptyList<EventParticipants>()
        var littleFinalParticipants = emptyList<EventParticipants>()

        while (round != targetRound) {

            val (winners, losers) = calculateRoundResults(
                event = event,
                pairs = pairs,
                round = round
            )

            if (winners.size + losers.size != pairs.size * 2) {
                println("RESTORE: ROUND $round IS NOT COMPLETE")
                return null
            }

            when (round) {

                Rounds.SELECTION, Rounds.SELECTION_TIE_BREAK -> {
                    return null
                }

                Rounds.TOP32 -> {
                    if (winners.size < 2) return null

                    pairs = createBattlePairs(winners)
                    round = Rounds.TOP16
                }

                Rounds.TOP16 -> {
                    if (winners.size < 2) return null

                    pairs = createBattlePairs(winners)
                    round = Rounds.TOP8
                }

                Rounds.TOP8 -> {
                    if (winners.size != 4) return null

                    pairs = createBattlePairs(winners)
                    round = Rounds.TOP4
                }

                Rounds.TOP4 -> {
                    if (winners.size != 2 || losers.size != 2) {
                        println("INVALID TOP4 RESULTS")
                        return null
                    }

                    bigFinalParticipants = winners
                    littleFinalParticipants = losers

                    pairs = createBattlePairs(losers)
                    round = Rounds.LITTLE_FINAL
                }

                Rounds.LITTLE_FINAL -> {
                    if (bigFinalParticipants.size != 2) {
                        println("BIG FINAL PARTICIPANTS NOT RESTORED")
                        return null
                    }

                    pairs = createBattlePairs(bigFinalParticipants)
                    round = Rounds.BIG_FINAL
                }

                Rounds.BIG_FINAL -> {
                    return null
                }
            }

            if (pairs.isEmpty()) return null
        }

        return RestoredBattleState(
            round = round,
            pairs = pairs,
            bigFinalParticipants = bigFinalParticipants,
            littleFinalParticipants = littleFinalParticipants
        )
    }

    val currentRoundFlow: Flow<Rounds?> =
        combine(
            eventsController.events,
            _currentEventId
        ) { events, eventId ->

            val event = events.firstOrNull { it.id == eventId }

            event?.currentRound
                ?.let { roundName ->
                    Rounds.entries.firstOrNull { it.name == roundName }
                }
        }.distinctUntilChanged()

    private fun calculateRoundResults(
        event: EventModel,
        pairs: List<BattlePair>,
        round: Rounds
    ): Pair<List<EventParticipants>, List<EventParticipants>> {

        val judgeIds = getNominationJudgeIds(event)

        val winners = mutableListOf<EventParticipants>()
        val losers = mutableListOf<EventParticipants>()

        if (judgeIds.isEmpty()) {
            return winners to losers
        }

        val configuredRounds = (
                event.nominationConfig
                    [event.currentNominationId]
                    ?.battleRoundsConfig
                    ?.get(round.name)
                    ?: 1
                ).coerceAtLeast(1)

        for (pair in pairs) {

            println("========== CALCULATE PAIR ==========")
            println("LEFT ID = ${pair.left.userId}")
            println("RIGHT ID = ${pair.right.userId}")
            println("JUDGES = $judgeIds")
            println("ROUND = ${round.name}")
            println("CONFIGURED ROUNDS = $configuredRounds")

            val left = event.participants[pair.left.userId]
            val right = event.participants[pair.right.userId]

            if (left == null || right == null) {
                println("ERROR: PARTICIPANT NOT FOUND")
                println("LEFT FOUND = ${left != null}")
                println("RIGHT FOUND = ${right != null}")
                continue
            }

            var leftWins = 0
            var rightWins = 0

            // Количество обязательных танцев
            val requiredRounds = configuredRounds

            // При настройке 2 сначала проводятся два танца.
            // Если счёт 1:1, потребуется третий.
            for (danceRound in 1..requiredRounds) {

                val leftVotes = judgeIds.count { judgeId ->

                    val leftScore = left.battlePoints[round.name]
                        ?.get(danceRound.toString())
                        ?.get(judgeId)

                    val rightScore = right.battlePoints[round.name]
                        ?.get(danceRound.toString())
                        ?.get(judgeId)

                    leftScore != null &&
                            rightScore != null &&
                            leftScore > rightScore
                }

                val rightVotes = judgeIds.count { judgeId ->

                    val leftScore = left.battlePoints[round.name]
                        ?.get(danceRound.toString())
                        ?.get(judgeId)

                    val rightScore = right.battlePoints[round.name]
                        ?.get(danceRound.toString())
                        ?.get(judgeId)

                    leftScore != null &&
                            rightScore != null &&
                            rightScore > leftScore
                }

                println(
                    "DANCE $danceRound: LEFT VOTES = $leftVotes, " +
                            "RIGHT VOTES = $rightVotes, " +
                            "EXPECTED = ${judgeIds.size}"
                )

                // Все судьи должны проголосовать
                if (leftVotes + rightVotes != judgeIds.size) {
                    println("ERROR: INCOMPLETE DANCE ROUND $danceRound")

                    judgeIds.forEach { judgeId ->
                        println(
                            "JUDGE $judgeId: " +
                                    "LEFT = ${left.battlePoints[round.name]
                                        ?.get(danceRound.toString())?.get(judgeId)}, " +
                                    "RIGHT = ${right.battlePoints[round.name]
                                        ?.get(danceRound.toString())?.get(judgeId)}"
                        )
                    }

                    break
                }

                if (leftVotes > judgeIds.size / 2) {
                    leftWins++
                } else {
                    rightWins++
                }
            }

            // Проверяем, завершены ли обязательные танцы
            val completedInitialRounds = leftWins + rightWins

            if (completedInitialRounds != requiredRounds) {
                continue
            }

            // Тай-брейк только при настройке двух танцев
            if (configuredRounds == 2 && leftWins == rightWins) {

                val danceRound = "3"

                var leftVotes = 0
                var rightVotes = 0

                for (judgeId in judgeIds) {

                    val leftScore = left.battlePoints[round.name]
                        ?.get(danceRound)
                        ?.get(judgeId)

                    val rightScore = right.battlePoints[round.name]
                        ?.get(danceRound)
                        ?.get(judgeId)

                    if (leftScore == null || rightScore == null) {
                        break
                    }

                    if (leftScore > rightScore) {
                        leftVotes++
                    } else {
                        rightVotes++
                    }
                }

                if (leftVotes + rightVotes != judgeIds.size) {
                    continue
                }

                if (leftVotes > judgeIds.size / 2) {
                    leftWins++
                } else {
                    rightWins++
                }
            }

            if (leftWins > rightWins) {
                winners.add(left)
                losers.add(right)
            } else {
                winners.add(right)
                losers.add(left)
            }
        }

        return winners to losers
    }

    fun getRoundResults(
        event: EventModel,
        round: Rounds
    ): Pair<List<EventParticipants>, List<EventParticipants>> {

        println("========== GET ROUND RESULTS ==========")
        println("ROUND = $round")
        println("EVENT PARTICIPANTS KEYS = ${event.participants.keys}")
        println("PAIRS COUNT = ${_currentRoundPairs.value.size}")

        _currentRoundPairs.value.forEachIndexed { index, pair ->
            println("PAIR $index LEFT ID = ${pair.left.userId}")
            println("PAIR $index RIGHT ID = ${pair.right.userId}")
            println("LEFT EXISTS = ${event.participants.containsKey(pair.left.userId)}")
            println("RIGHT EXISTS = ${event.participants.containsKey(pair.right.userId)}")
        }

        return calculateRoundResults(
            event = event,
            pairs = _currentRoundPairs.value,
            round = round
        )
    }

    fun buildNextRound() {
        viewModelScope.launch {
            val event = currentEvent.first() ?: return@launch
            val currentRound = _currentRound.value

            val (winners, losers) = getRoundResults(
                event = event,
                round = currentRound
            )

            val expectedParticipants = _currentRoundPairs.value.size * 2

            if (winners.size + losers.size != expectedParticipants) {
                println("ERROR: Не все пары завершили раунд $currentRound")
                println("EXPECTED PARTICIPANTS = $expectedParticipants")
                println("PROCESSED PARTICIPANTS = ${winners.size + losers.size}")
                return@launch
            }

            println("BUILD NEXT ROUND")
            println("ROUND = $currentRound")
            println("BATTLE RESULTS COUNT = ${_battleResults.size}")
            println("WINNERS COUNT = ${winners.size}")
            println("LOSERS COUNT = ${losers.size}")

            _battleResults.forEachIndexed { index, result ->
                println(
                    "RESULT[$index]: " +
                            "${result.winner.name} vs ${result.looser.name}"
                )
            }

            winners.forEach {
                println("WINNER = ${it.name}")
            }

            losers.forEach {
                println("LOSER = ${it.name}")
            }

            when (currentRound) {

                Rounds.TOP32,
                Rounds.TOP16,
                Rounds.TOP8 -> {

                    val nextRound = when (currentRound) {
                        Rounds.TOP32 -> Rounds.TOP16
                        Rounds.TOP16 -> Rounds.TOP8
                        Rounds.TOP8 -> Rounds.TOP4
                        else -> return@launch
                    }

                    if (winners.size < 2) {
                        println("ERROR: Недостаточно победителей для следующего раунда")
                        return@launch
                    }

                    val nextPairs = createBattlePairs(winners)

                    if (nextPairs.isEmpty()) {
                        println("ERROR: Не удалось создать пары следующего раунда")
                        return@launch
                    }

                    _currentRoundPairs.value = nextPairs

                    _currentPairIndex.value = 0
                    setCurrentPairIndex(0)

                    _currentRound.value = nextRound
                    setCurrentRound(nextRound.name)

                    _currentBattleRound.value = 1
                    setCurrentBattleRound(1)

                    _battleResults.clear()

                    println("ROUND SUCCESSFULLY STARTED = ${nextRound.name}")
                }

                Rounds.TOP4 -> {

                    if (winners.size != 2 || losers.size != 2) {
                        println("ERROR: TOP4 должен дать 2 победителей и 2 проигравших")
                        return@launch
                    }

                    _bigFinalParticipants.value = winners
                    _littleFinalParticipants.value = losers

                    _currentRound.value = Rounds.LITTLE_FINAL
                    setCurrentRound(Rounds.LITTLE_FINAL.name)

                    _currentBattleRound.value = 1
                    setCurrentBattleRound(1)

                    _currentRoundPairs.value = createBattlePairs(losers)

                    _currentPairIndex.value = 0
                    setCurrentPairIndex(0)

                    _battleResults.clear()

                    println("START LITTLE FINAL")
                }

                Rounds.LITTLE_FINAL -> {

                    if (winners.size != 1 || losers.size != 1) {
                        println("ERROR: LITTLE FINAL должен дать 1 победителя и 1 проигравшего")
                        return@launch
                    }

                    println("3 PLACE = ${winners.first().name}")
                    println("4 PLACE = ${losers.first().name}")

                    val bigFinalParticipants = _bigFinalParticipants.value

                    if (bigFinalParticipants.size != 2) {
                        println("ERROR: нет двух участников большого финала")
                        return@launch
                    }

                    _currentRound.value = Rounds.BIG_FINAL
                    setCurrentRound(Rounds.BIG_FINAL.name)

                    _currentBattleRound.value = 1
                    setCurrentBattleRound(1)

                    _currentRoundPairs.value =
                        createBattlePairs(bigFinalParticipants)

                    _currentPairIndex.value = 0
                    setCurrentPairIndex(0)

                    _battleResults.clear()

                    println("START BIG FINAL")
                }
                Rounds.BIG_FINAL -> {
                    if (winners.size != 1 || losers.size != 1) {
                        println("ERROR: BIG FINAL должен дать 1 победителя и 1 проигравшего")
                        return@launch
                    }

                    val firstPlace = winners.first()
                    val secondPlace = losers.first()

                    println("1 PLACE = ${firstPlace.name}")
                    println("2 PLACE = ${secondPlace.name}")

                    _winner.value = firstPlace
                    _currentRoundPairs.value = emptyList()
                    _battleResults.clear()

                    finishEvent(firstPlace, secondPlace)
                }

                Rounds.SELECTION_TIE_BREAK -> {

                }

                Rounds.SELECTION -> {
                    println("SELECTION is not a battle round")
                    return@launch
                }
            }
        }
    }

    private fun syncBattleState(event: EventModel) {
        val eventId = _currentEventId.value ?: return

        // Синхронизируем только выбранное событие.
        if (event.id != eventId) return

        // Первичная инициализация должна завершиться раньше синхронизации.
        val initializationKey = "$eventId:${event.currentNominationId}"

        println("========== SYNC DEBUG ==========")
        println("EVENT ID: $eventId")
        println("NOMINATION: ${event.currentNominationId}")
        println("INITIALIZATION KEY: $initializationKey")
        println("INITIALIZED: ${initializationKey in initializedBattleEventIds}")
        println("FIREBASE ROUND: ${event.currentRound}")
        println("LOCAL ROUND: ${_currentRound.value}")
        println("LOCAL PAIRS: ${_currentRoundPairs.value.size}")
        println("PARTICIPANTS: ${event.participants.size}")
        println(
            "NOMINATION PARTICIPANTS: ${
                event.participants.values.count {
                    it.nominationId == event.currentNominationId
                }
            }"
        )
        println("================================")
        if (initializationKey !in initializedBattleEventIds) return

        val targetRound = Rounds.entries.firstOrNull {
            it.name == event.currentRound
        } ?: return

// Финальный баттл уже завершён — не восстанавливаем его пары
// при обновлении protocolUrl и других полей события.
        if (
            targetRound == Rounds.BIG_FINAL &&
            _currentRound.value == Rounds.BIG_FINAL &&
            _currentRoundPairs.value.isEmpty() &&
            _winner.value != null
        ) {
            println("SYNC SKIPPED: BIG_FINAL ALREADY FINISHED")
            return
        }

        // Если раунд не изменился, обновляем только индекс пары.
        if (
            targetRound == _currentRound.value &&
            _currentRoundPairs.value.isNotEmpty()
        ) {
            val newIndex = event.currentPairIndex.coerceIn(
                0,
                (_currentRoundPairs.value.size - 1).coerceAtLeast(0)
            )

            _currentPairIndex.value = newIndex
            _currentBattleRound.value = event.currentBattleRound.coerceAtLeast(1)

            return
        }

        println("========== SPECTATOR BATTLE SYNC ==========")
        println("OLD ROUND: ${_currentRound.value}")
        println("NEW ROUND: $targetRound")

        val firstRound = _firstRound.value

        val qualifiedCount = when (firstRound) {
            Rounds.TOP32 -> 32
            Rounds.TOP16 -> 16
            Rounds.TOP8 -> 8
            Rounds.TOP4 -> 4
            else -> event.participants.size
        }

        val qualified = event.participants.values
            .filter {
                it.nominationId == event.currentNominationId
            }
            .sortedByDescending {
                it.selectionPoints.values.sum()
            }
            .take(qualifiedCount)

        val firstPairs = createFirstBattlePairs(qualified)

        if (firstPairs.isEmpty()) {
            println("SYNC ERROR: FIRST PAIRS ARE EMPTY")
            return
        }

        val restored = restoreBattleState(
            event = event,
            firstRound = firstRound,
            firstPairs = firstPairs,
            targetRound = targetRound
        )

        if (restored == null || restored.pairs.isEmpty()) {
            println("SYNC ERROR: FAILED TO RESTORE $targetRound")
            return
        }

        // Обновляем локальное состояние зрителя.
        _bigFinalParticipants.value = restored.bigFinalParticipants
        _littleFinalParticipants.value = restored.littleFinalParticipants

        _currentRoundPairs.value = restored.pairs

        _currentPairIndex.value = event.currentPairIndex.coerceIn(
            0,
            (restored.pairs.size - 1).coerceAtLeast(0)
        )

        _currentRound.value = restored.round
        _currentBattleRound.value = event.currentBattleRound.coerceAtLeast(1)

        println("SYNC SUCCESS")
        println("ROUND: ${restored.round}")
        println("PAIRS: ${restored.pairs}")
        println("PAIR INDEX: ${_currentPairIndex.value}")
        println("===========================================")
    }


    fun createFirstBattlePairs(
        list: List<EventParticipants>
    ): List<BattlePair> {

        val sorted = list.sortedByDescending {
            it.selectionPoints.values.sum()
        }

        val pairs = mutableListOf<BattlePair>()

        val half = sorted.size / 2

        for (i in 0 until half) {

            val blue = sorted[sorted.size - 1 - i]
            val red = sorted[i]

            pairs += BattlePair(
                left = blue,   // слева, синий
                right = red    // справа, красный
            )
        }

        return pairs
    }

    fun createBattlePairs(list: List<EventParticipants>): List<BattlePair> {
        val pairs = mutableListOf<BattlePair>()

        // Берём по 2 участника подряд
        for (i in list.indices step 2) {
            if (i + 1 < list.size) {
                pairs += BattlePair(list[i], list[i + 1])
            }
        }
        println("Log: pairs - $pairs")
        return pairs
    }

    fun finishEvent(
        firstPlace: EventParticipants,
        secondPlace: EventParticipants
    ) {
        val eventId = _currentEventId.value ?: return

        val event = events.value.firstOrNull { it.id == eventId }
            ?: return

        // Определяем 3-е и 4-е места по малому финалу
        val littleFinalResults = calculateRoundResults(
            event = event,
            pairs = createBattlePairs(_littleFinalParticipants.value),
            round = Rounds.LITTLE_FINAL
        )

        val thirdPlace = littleFinalResults.first.singleOrNull()
        val fourthPlace = littleFinalResults.second.singleOrNull()

        if (thirdPlace == null || fourthPlace == null) {
            println("ERROR: Не удалось определить 3-е и 4-е места")
            return
        }

        println("1 PLACE = ${firstPlace.name}")
        println("2 PLACE = ${secondPlace.name}")
        println("3 PLACE = ${thirdPlace.name}")
        println("4 PLACE = ${fourthPlace.name}")

        // Приоритет раундов: чем больше значение,
        // тем дальше участник прошёл в турнире.
        val roundPriority = mapOf(
            Rounds.TOP32.name to 1,
            Rounds.TOP16.name to 2,
            Rounds.TOP8.name to 3,
            Rounds.TOP4.name to 4,
            Rounds.LITTLE_FINAL.name to 5,
            Rounds.BIG_FINAL.name to 6
        )

        val finalPlaces = mapOf(
            firstPlace.userId to 1,
            secondPlace.userId to 2,
            thirdPlace.userId to 3,
            fourthPlace.userId to 4
        )

        // Участники, не занявшие первые четыре места
        val remainingParticipants = event.participants.values
            .filter {
                it.battlePoints.isNotEmpty() &&
                        it.userId !in finalPlaces
            }
            .sortedWith(
                compareByDescending<EventParticipants> { participant ->

                    participant.battlePoints.keys
                        .mapNotNull { roundPriority[it] }
                        .maxOrNull() ?: 0

                }.thenByDescending { participant ->

                    val lastRound = participant.battlePoints.keys
                        .filter { it in roundPriority }
                        .maxByOrNull {
                            roundPriority[it] ?: 0
                        }

                    lastRound?.let { stage ->
                        participant.battlePoints[stage]
                            ?.values
                            ?.sumOf { danceRoundScores ->
                                danceRoundScores.values.sum()
                            }
                    } ?: 0
                }
            )

        // Формируем итоговый список
        val rankedParticipants = event.participants.values.map { participant ->

            val position = finalPlaces[participant.userId]
                ?: remainingParticipants.indexOfFirst {
                    it.userId == participant.userId
                }.let { index ->
                    if (index >= 0) index + 5 else 0
                }

            participant.copy(battlePosition = position)
        }

        rankedParticipants.forEach {
            println(
                "FINAL RESULT: ${it.name}, " +
                        "POSITION = ${it.battlePosition}"
            )
        }

        val updatedEvent = event.copy(
            participants = rankedParticipants.associateBy { it.userId }
        )

        // Обновляем локальное состояние
        eventsController.updateEvents { events ->
            events.map {
                if (it.id == eventId) updatedEvent else it
            }
        }

        _winner.value = firstPlace
        _currentRoundPairs.value = emptyList()
        _battleResults.clear()

        val usersList = rankedParticipants.map { it.userId }
        val battlePositions = rankedParticipants.map { it.battlePosition }

        // Сначала сохраняем места, затем отправляем протокол
        viewModelScope.launch {
            try {
                battleUseCases.setBattleResult.setBattlePosition(
                    eventId = eventId,
                    usersList = usersList,
                    battlePositions = battlePositions
                )

                sendFinishEvent(updatedEvent)

            } catch (e: Exception) {
                println("FINISH EVENT ERROR: ${e.message}")
                e.printStackTrace()
            }
        }
    }


    fun sendFinishEvent(event: EventModel) {
        viewModelScope.launch {
            try {
                // Создаём протокол Google Sheets
                val protocolUrl = battleUseCases.setBattleProtocol.sendBattleProtocol(
                    event.participants.values.map { it.toEventParticipantsDomain() },
                    event.toEventDomainModel(),
                    judges.value.map { it.toJudgeDomainModel() }
                )

                if (protocolUrl.isNullOrBlank()) {
                    println("PROTOCOL ERROR: URL is empty")
                    return@launch
                }

                eventsUseCases.setProtocolUrl.setProtocol(
                    eventId = event.id,
                    nominationId = event.currentNominationId,
                    protocolUrl = protocolUrl
                )

                println("PROTOCOL URL SAVED TO FIREBASE")

            } catch (e: Exception) {
                println("FINISH EVENT ERROR: ${e.message}")
            }
        }
    }

//<--- Battle Case ---

    //--- UI state --->

    private val _userAvatarOnLoading: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val userAvatarOnLoading: StateFlow<Boolean> = _userAvatarOnLoading


    var elementTabPosition by mutableStateOf(0)

    var element by mutableStateOf(ElementModel())
        private set
    var elementRating by mutableStateOf(0)
        private set

    var checkedState by mutableStateOf(true)
        private set

    fun changeCheckedState() {
        checkedState = !checkedState
    }

    fun addElement(currentElement: ElementModel) {
        element = currentElement
    }

    fun addElementRating(rating: Int) {
        elementRating = rating
    }

    fun uploadNewUserAvatar(authUid: String, bytes: ByteArray) {
        viewModelScope.launch {
            _userAvatarOnLoading.value = true

            try {
                pupilUseCases.uploadAvatar(
                    authUid = authUid,
                    image = bytes
                ).onSuccess { _, _ ->
                    println("Avatar uploaded successfully")
                }.onFail { _, _ ->
                    println("Avatar upload failed")
                }.onException { _, _ ->
                    println("Avatar upload exception")
                }
            } finally {
                _userAvatarOnLoading.value = false
            }
        }
    }

    //<--- UI state --->
    private val mainDataController = MainDataController(
        pupilsController,
        eventsController,
        elementsController,
        bboysController,
        judgesController
    )

    private val restoreRequestedEventIds = mutableSetOf<String>()

    init {
        loadData()

        viewModelScope.launch {
            currentEvent.collect { event ->
                if (event == null) return@collect

                val initializationKey =
                    "${event.id}:${event.currentNominationId}"

                println("========== INIT COLLECT ==========")
                println("EVENT: ${event.id}")
                println("ROUND: ${event.currentRound}")
                println("NOMINATION: ${event.currentNominationId}")
                println("INITIALIZED: ${initializationKey in initializedBattleEventIds}")

                if (
                    event.currentRound.isNotBlank() &&
                    event.currentRound != Rounds.SELECTION.name &&
                    initializationKey !in initializedBattleEventIds &&
                    restoreRequestedEventIds.add(initializationKey)
                ) {
                    println("RESTORE BATTLE AFTER APP START")

                    startFirstRound(
                        participants = event.participants.values.toList()
                    )
                } else {
                    syncBattleState(event)
                }
            }
        }
    }


    //--- Registration to Battle Case --->

    fun registerToEvent(event: EventModel) {
        viewModelScope.launch {
            _currentPupil.value?.let {
                eventsUseCases.registerToEvent.registerToEvent(
                    it.toPupilDomainModel(),
                    event.toEventDomainModel()
                )
            }  // Преобразуй в нужный формат
        }
    }

    fun unregisterToEvent(event: EventModel) {
        viewModelScope.launch {
            _currentPupil.value?.let {
                eventsUseCases.unregisterFromEvent.unregisterFromEvent(
                    it.toPupilDomainModel(),
                    event.toEventDomainModel()
                )
            }  // Преобразуй в нужный формат
        }
    }

    fun registerJudgeToEvent(event: EventModel, judge: JudgeModel) {
        viewModelScope.launch {
            judgesUseCases.registerJudgeToEvent.registerJudgeToEvent(
                judge.toJudgeDomainModel(),
                event.toEventDomainModel()
            )
        }
    }

    fun unregisterJudgeFromEvent(event: EventModel, judge: JudgeModel) {
        viewModelScope.launch {
            judgesUseCases.unregisterJudgeToEvent.unregisterJudgeToEvent(
                judge.toJudgeDomainModel(),
                event.toEventDomainModel()
            )
        }
    }


    //<--- Registration to Battle Case ---

    suspend fun saveCurrentFcmToken(authUid: String) {
        try {
            println("FCM_DEBUG: requesting token")

            val token = fcmTokenProvider.getToken()

            println("FCM_DEBUG: token received")

            if (token != null) {

                additionalUseCases.saveFcmToken(
                    authUid = authUid,
                    token = token
                )
            }

            println("FCM_DEBUG: token saved successfully")
        } catch (e: Exception) {
            println("FCM_DEBUG: failed to save token: ${e.message}")
            throw e
        }
    }

    val homeUiState = combine(
        combine(
            currentPupil,
            freezeElements,
            powerElements
        ) { pupil, freezes, powerMoves ->
            Triple(pupil, freezes, powerMoves)
        },
        combine(
            ofpElements,
            stretchElements,
            footWorkElements
        ) { ofp, stretch, footWork ->
            Triple(ofp, stretch, footWork)
        }
    ) { first, second ->

        val (pupil, freezes, powerMoves) = first
        val (ofp, stretch, footWork) = second

        if (
            pupil != null &&
            freezes != null &&
            powerMoves != null &&
            ofp != null &&
            stretch != null &&
            footWork != null
        ) {
            HomeUiState.Content(
                pupil = pupil,
                freezes = freezes,
                powerMoves = powerMoves,
                ofp = ofp,
                stretch = stretch,
                footWork = footWork
            )
        } else {
            HomeUiState.Loading
        }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState.Loading
    )

    private var isDataLoadingStarted = false

    fun loadData() {
        if (isDataLoadingStarted) return
        println("loadData")
        isDataLoadingStarted = true

        mainDataController.loadData()
    }
}

private data class RestoredBattleState(
    val round: Rounds,
    val pairs: List<BattlePair>,
    val bigFinalParticipants: List<EventParticipants>,
    val littleFinalParticipants: List<EventParticipants>
)