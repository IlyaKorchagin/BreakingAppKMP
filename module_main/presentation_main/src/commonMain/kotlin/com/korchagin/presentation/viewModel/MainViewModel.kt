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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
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

    val isSelectionFinished =
        selectionController.isSelectionFinished

    val isCurrentSelectionGroupComplete =
        selectionController.isCurrentSelectionGroupComplete


    fun setSelectionPoints(participantId: String, point: Float) =
        selectionController.setSelectionPoints(participantId, point)

    fun nextSelectionGroup() =
        selectionController.nextSelectionGroup()

    fun sendSelectionResult() =
        selectionController.sendSelectionResult()

    private val battleController = BattleController(
        currentEvent = currentEvent
    )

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

    private val bigFinal
        get() = battleController.bigFinal

    // Победитель и финалисты
    private val _winner
        get() = battleController._winner

    val winner = battleController.winner

    private val _littleFinalParticipants
        get() = battleController._littleFinalParticipants

    private val _bigFinalParticipants
        get() = battleController._bigFinalParticipants

    private val _bigFinalWinner
        get() = battleController._bigFinalWinner

    private val _bigFinalLoser
        get() = battleController._bigFinalLoser

    // Оценки
    private val _battlePoints
        get() = battleController._battlePoints

    val battlePoints = battleController.battlePoints

    val isFullBattleRoundComplete =
        battleController.isFullBattleRoundComplete

    val isCurrentBattleComplete =
        battleController.isCurrentBattleComplete

    fun setCurrentEvent(eventId: String) {
        _currentEventId.value = eventId
    }


    fun getSelectionPoints(
        pupilId: String,
        judgeId: String?
    ): Flow<Double> {


        val eventId = _currentEventId.value ?: return flowOf(0.0)
        val safeJudgeId = judgeId ?: return flowOf(0.0)

        return selectionUseCases
            .getSelectionPoints
            .getSelectionPoints(eventId, pupilId, safeJudgeId)

    }


    fun getJudgeResults(
        pair: BattlePair,
        event: EventModel,
        round: Rounds
    ): List<JudgeResult> {

        val left = event.participants[pair.left.userId]
            ?: return emptyList()

        val right = event.participants[pair.right.userId]
            ?: return emptyList()

        return event.judges.keys.map { rawJudgeId ->

            val judgeId = rawJudgeId.removePrefix("judge_")

            val leftScore = left.battlePoints[round.name]?.get(judgeId)
            val rightScore = right.battlePoints[round.name]?.get(judgeId)

            val isVoted = leftScore != null && rightScore != null

            val winnerId = when {
                !isVoted -> ""
                leftScore!! > rightScore!! -> left.userId
                rightScore > leftScore -> right.userId
                else -> ""
            }

            println(
                "JUDGE RESULT: judge=$judgeId, " +
                        "left=${leftScore}, right=${rightScore}, " +
                        "isVoted=$isVoted, winner=$winnerId"
            )

            JudgeResult(
                judgeName = getJudgeName(judgeId),
                winnerId = winnerId,
                isVoted = isVoted
            )
        }
    }


    private fun getJudgeName(judgeId: String): String {
        val normalizedId = judgeId
            .removePrefix("judge_")
            .trim()
        println("judges - ${judges.value}")

        return judges.value.firstOrNull {
            it.id.toString().removePrefix("judge_").trim() == normalizedId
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
        val round = _currentRound.value.name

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
                round = round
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
                    val leftParticipant =
                        updatedParticipants[result.left.userId]

                    if (leftParticipant != null) {

                        val updatedBattlePoints =
                            leftParticipant.battlePoints
                                .toMutableMap()

                        val roundPoints =
                            updatedBattlePoints[round]
                                ?.toMutableMap()
                                ?: mutableMapOf()

                        roundPoints[judgeId] = result.leftScore

                        updatedBattlePoints[round] = roundPoints

                        updatedParticipants[result.left.userId] =
                            leftParticipant.copy(
                                battlePoints = updatedBattlePoints
                            )
                    }

                    // RIGHT
                    val rightParticipant =
                        updatedParticipants[result.right.userId]

                    if (rightParticipant != null) {

                        val updatedBattlePoints =
                            rightParticipant.battlePoints
                                .toMutableMap()

                        val roundPoints =
                            updatedBattlePoints[round]
                                ?.toMutableMap()
                                ?: mutableMapOf()

                        roundPoints[judgeId] = result.rightScore

                        updatedBattlePoints[round] = roundPoints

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

        _currentPairIndex.value += 1

        if (_currentPairIndex.value >= _currentRoundPairs.value.size) {
            return
        }

        println("next pair - ${_currentPairIndex.value}")
        setCurrentPairIndex(_currentPairIndex.value)
    }

    private val initializedBattleEventIds = mutableSetOf<String>()

    fun startFirstRound(participants: List<EventParticipants>) {
        val eventId = _currentEventId.value ?: return

        if (eventId in initializedBattleEventIds) {
            println("BATTLE ALREADY INITIALIZED: $eventId")
            return
        }

        if (participants.size < 2) {
            println("NOT ENOUGH PARTICIPANTS TO START BATTLE")
            return
        }

        viewModelScope.launch {
            val event = currentEvent.first() ?: return@launch

            if (event.id != eventId) return@launch

            // Определяем первоначальный раунд по количеству участников.
            val firstRound = when {
                participants.size >= 32 -> Rounds.TOP32
                participants.size >= 16 -> Rounds.TOP16
                participants.size >= 8 -> Rounds.TOP8
                participants.size >= 4 -> Rounds.TOP4
                else -> Rounds.BIG_FINAL
            }

            val qualifiedCount = when (firstRound) {
                Rounds.TOP32 -> 32
                Rounds.TOP16 -> 16
                Rounds.TOP8 -> 8
                Rounds.TOP4 -> 4
                else -> participants.size
            }

            val qualified = participants
                .sortedByDescending { it.selectionPoints.values.sum() }
                .take(qualifiedCount)

            val firstPairs = createFirstBattlePairs(qualified)

            if (firstPairs.isEmpty()) {
                println("FAILED TO CREATE FIRST ROUND PAIRS")
                return@launch
            }

            // Читаем сохранённый раунд.
            val savedRound = if (event.currentRound.isBlank()) {
                firstRound
            } else {
                Rounds.values().firstOrNull {
                    it.name == event.currentRound
                } ?: run {
                    println("UNKNOWN SAVED ROUND: ${event.currentRound}")
                    return@launch
                }
            }

            // Восстанавливаем пары и участников финалов.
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

            // Обновляем состояние ViewModel.
            _firstRound.value = firstRound
            _currentRound.value = restored.round
            _currentRoundPairs.value = restored.pairs

            _bigFinalParticipants.value = restored.bigFinalParticipants
            _littleFinalParticipants.value = restored.littleFinalParticipants

            // Восстанавливаем индекс текущей пары.
            val restoredIndex = event.currentPairIndex.coerceIn(
                0,
                (restored.pairs.size - 1).coerceAtLeast(0)
            )

            _currentPairIndex.value = restoredIndex

            // Если это совершенно новый турнир — сохраняем первый раунд.
            if (event.currentRound.isBlank()) {
                setCurrentRound(firstRound.name)
                setCurrentPairIndex(0)
            }

            initializedBattleEventIds.add(eventId)

            println("BATTLE RESTORED SUCCESSFULLY")
            println("FIRST ROUND = ${firstRound.name}")
            println("CURRENT ROUND = ${restored.round.name}")
            println("PAIRS COUNT = ${restored.pairs.size}")
            println("PAIR INDEX = $restoredIndex")
            println("BIG FINAL PARTICIPANTS = ${restored.bigFinalParticipants.size}")
            println("LITTLE FINAL PARTICIPANTS = ${restored.littleFinalParticipants.size}")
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

            when (round) {

                Rounds.SELECTION -> {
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

    private fun calculateRoundResults(
        event: EventModel,
        pairs: List<BattlePair>,
        round: Rounds
    ): Pair<List<EventParticipants>, List<EventParticipants>> {

        val judgeIds = event.judges.keys
            .map { it.removePrefix("judge_") }
            .toSet()

        val winners = mutableListOf<EventParticipants>()
        val losers = mutableListOf<EventParticipants>()

        pairs.forEach { pair ->

            val left = event.participants[pair.left.userId]
                ?: return@forEach

            val right = event.participants[pair.right.userId]
                ?: return@forEach

            val leftScore = judgeIds.sumOf { judgeId ->
                left.battlePoints[round.name]?.get(judgeId) ?: 0
            }

            val rightScore = judgeIds.sumOf { judgeId ->
                right.battlePoints[round.name]?.get(judgeId) ?: 0
            }

            if (leftScore >= rightScore) {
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
        if (eventId !in initializedBattleEventIds) return

        val targetRound = Rounds.values().firstOrNull {
            it.name == event.currentRound
        } ?: return

        // Если раунд не изменился, обновляем только индекс пары.
        if (targetRound == _currentRound.value) {
            val newIndex = event.currentPairIndex.coerceIn(
                0,
                (_currentRoundPairs.value.size - 1).coerceAtLeast(0)
            )

            _currentPairIndex.value = newIndex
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

                    participant.battlePoints[lastRound]
                        ?.values
                        ?.sum() ?: 0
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

    private val _screenWidth = MutableStateFlow(379)
    val screenWidth: StateFlow<Int> = _screenWidth

    fun setScreenWidth(width: Int) {
        _screenWidth.value = width
    }

    private val _screenHeight = MutableStateFlow(640)
    val screenHeight: StateFlow<Int> = _screenHeight

    fun setScreenHeight(height: Int) {
        _screenHeight.value = height
    }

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

    init {
        loadData()
        viewModelScope.launch {
            currentEvent.collect { event ->
                if (event != null) {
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