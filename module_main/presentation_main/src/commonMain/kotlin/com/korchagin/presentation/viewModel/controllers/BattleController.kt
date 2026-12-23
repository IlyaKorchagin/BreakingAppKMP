package com.korchagin.presentation.viewModel.controllers

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.korchagin.module_common.Rounds
import com.korchagin.presentation.models.battle.BattlePair
import com.korchagin.presentation.models.battle.BattleResult
import com.korchagin.presentation.models.battle.EventModel
import com.korchagin.presentation.models.battle.EventParticipants
import com.korchagin.presentation.viewModel.getNominationJudgeIds
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update

class BattleController(
    private val currentEvent: Flow<EventModel?>
) {

    // =========================================================
    // 1. СОСТОЯНИЕ ТУРНИРА
    // =========================================================

    // Текущий раунд и пары
    internal val _currentRoundPairs =
        MutableStateFlow<List<BattlePair>>(emptyList())

    val currentRoundPairs = _currentRoundPairs.asStateFlow()

    internal val _currentRound =
        MutableStateFlow(Rounds.SELECTION)

    val currentRound = _currentRound.asStateFlow()

    // Первый раунд основной сетки
    internal val _firstRound =
        MutableStateFlow(Rounds.TOP32)

    // Индекс текущей пары
    internal val _currentPairIndex =
        MutableStateFlow(0)

    val currentPairIndex = _currentPairIndex.asStateFlow()


    // =========================================================
    // 2. ТЕКУЩИЙ ТАНЦЕВАЛЬНЫЙ РАУНД
    // =========================================================

    internal val _currentBattleRound =
        MutableStateFlow(1)

    val currentBattleRound = _currentBattleRound.asStateFlow()

    fun getCurrentBattleRound(): Int {
        return _currentBattleRound.value
    }

    fun getCurrentRound(): Rounds {
        return _currentRound.value
    }


    // =========================================================
    // 3. ПЕРЕБАТЛОВКА ПРОХОДНОЙ ГРАНИЦЫ
    // =========================================================

    internal val _tieBreakParticipants =
        MutableStateFlow<List<EventParticipants>>(emptyList())

    val tieBreakParticipants = _tieBreakParticipants.asStateFlow()

    internal val _tieBreakSlots =
        MutableStateFlow(0)

    val tieBreakSlots = _tieBreakSlots.asStateFlow()

    internal val _tieBreakAutomaticQualified =
        MutableStateFlow<List<EventParticipants>>(emptyList())

    val tieBreakAutomaticQualified =
        _tieBreakAutomaticQualified.asStateFlow()

    fun setTieBreak(
        participants: List<EventParticipants>,
        slots: Int,
        automaticQualified: List<EventParticipants>
    ) {
        _tieBreakParticipants.value = participants
        _tieBreakSlots.value = slots
        _tieBreakAutomaticQualified.value = automaticQualified

        println("TIE-BREAK SET")
        println("PARTICIPANTS = ${participants.map { it.name }}")
        println("AUTOMATIC QUALIFIED = ${automaticQualified.map { it.name }}")
        println("SLOTS = $slots")
    }

    fun clearTieBreak() {
        _tieBreakParticipants.value = emptyList()
        _tieBreakAutomaticQualified.value = emptyList()
        _tieBreakSlots.value = 0
    }


    // =========================================================
    // 4. РЕЗУЛЬТАТЫ БАТТЛОВ
    // =========================================================

    internal val _battleResults =
        mutableListOf<BattleResult>()

    fun addBattleResult(result: BattleResult) {
        _battleResults.add(result)
    }


    // =========================================================
    // 5. СОСТОЯНИЕ ФИНАЛОВ
    // =========================================================

    internal val littleFinal: MutableState<Boolean> =
        mutableStateOf(false)

    internal val _winner =
        MutableStateFlow<EventParticipants?>(null)

    val winner = _winner.asStateFlow()

    internal val _littleFinalParticipants =
        MutableStateFlow<List<EventParticipants>>(emptyList())

    internal val _bigFinalParticipants =
        MutableStateFlow<List<EventParticipants>>(emptyList())


    // =========================================================
    // 6. ЛОКАЛЬНЫЕ ОЦЕНКИ СУДЕЙ
    // =========================================================

    internal val _battlePoints =
        MutableStateFlow<Map<String, Map<String, Map<String, Int>>>>(
            emptyMap()
        )

    fun setBattlePoints(
        pairId: String,
        judgeId: String,
        leftScore: Int,
        rightScore: Int
    ) {
        _battlePoints.update { current ->
            val pairMap = current[pairId]?.toMutableMap() ?: mutableMapOf()

            // Оценка левого участника
            val leftMap = pairMap["left"]?.toMutableMap() ?: mutableMapOf()
            leftMap[judgeId] = leftScore
            pairMap["left"] = leftMap

            // Оценка правого участника
            val rightMap = pairMap["right"]?.toMutableMap() ?: mutableMapOf()
            rightMap[judgeId] = rightScore
            pairMap["right"] = rightMap

            current + (pairId to pairMap)
        }
    }


    // =========================================================
    // 7. ВЫЧИСЛЯЕМЫЕ СОСТОЯНИЯ
    // =========================================================


    // Проверка завершения всех пар текущего раунда
    val isFullBattleRoundComplete: Flow<Boolean> =
        combine(
            currentEvent,
            currentRoundPairs,
            currentRound
        ) { event, pairs, round ->

            if (event == null || pairs.isEmpty()) {
                false
            } else {
                val judgeIds = event.getNominationJudgeIds()
                val nomination = event.nominationConfig[event.currentNominationId]

                val configuredRounds =
                    (nomination?.battleRoundsConfig?.get(round.name) ?: 1)
                        .coerceAtLeast(1)

                judgeIds.isNotEmpty() && pairs.all { pair ->
                    val left = event.participants[pair.left.userId]
                    val right = event.participants[pair.right.userId]

                    left != null &&
                            right != null &&
                            isPairBattleComplete(
                                left = left,
                                right = right,
                                judges = judgeIds,
                                round = round.name,
                                configuredRounds = configuredRounds
                            )
                }
            }
        }.distinctUntilChanged()


    // Проверка завершения текущего танцевального раунда пары
    val isCurrentBattleComplete: Flow<Boolean> =
        combine(
            currentEvent,
            currentRoundPairs,
            currentPairIndex,
            currentRound,
            currentBattleRound
        ) { event, pairs, pairIndex, round, danceRound ->

            if (event == null) return@combine false

            val pair = pairs.getOrNull(pairIndex)
                ?: return@combine false

            val judgeIds = event.getNominationJudgeIds()

            if (judgeIds.isEmpty()) return@combine false

            val leftParticipant = event.participants[pair.left.userId]
                ?: return@combine false

            val rightParticipant = event.participants[pair.right.userId]
                ?: return@combine false

            judgeIds.all { judgeId ->
                val leftScore = leftParticipant.battlePoints[round.name]
                    ?.get(danceRound.toString())
                    ?.get(judgeId)

                val rightScore = rightParticipant.battlePoints[round.name]
                    ?.get(danceRound.toString())
                    ?.get(judgeId)

                leftScore != null && rightScore != null
            }
        }.distinctUntilChanged()


    // =========================================================
    // 8. ВНУТРЕННЯЯ ЛОГИКА ПРОВЕРКИ ЗАВЕРШЕНИЯ БАТТЛА
    // =========================================================

    private fun isPairBattleComplete(
        left: EventParticipants,
        right: EventParticipants,
        judges: Set<String>,
        round: String,
        configuredRounds: Int
    ): Boolean {

        fun isDanceComplete(dance: Int): Boolean {
            return left.isBattleComplete(judges, round, dance) &&
                    right.isBattleComplete(judges, round, dance)
        }

        // Проверяем все обязательные танцы
        for (dance in 1..configuredRounds) {
            if (!isDanceComplete(dance)) return false
        }

        // При двух танцах проверяем ничью 1:1
        if (configuredRounds == 2) {
            val firstWinner = getDanceWinner(left, right, judges, round, 1)
            val secondWinner = getDanceWinner(left, right, judges, round, 2)

            if (firstWinner != secondWinner) {
                return isDanceComplete(3)
            }
        }

        return true
    }


    // Определение победителя отдельного танца
    private fun getDanceWinner(
        left: EventParticipants,
        right: EventParticipants,
        judges: Set<String>,
        round: String,
        dance: Int
    ): Int {

        val leftVotes = judges.count { judgeId ->
            val leftScore = left.battlePoints[round]
                ?.get(dance.toString())
                ?.get(judgeId)

            val rightScore = right.battlePoints[round]
                ?.get(dance.toString())
                ?.get(judgeId)

            leftScore != null &&
                    rightScore != null &&
                    leftScore > rightScore
        }

        return if (leftVotes > judges.size / 2) 1 else 2
    }


    // Проверка наличия оценок от всех судей за танец
    private fun EventParticipants.isBattleComplete(
        judges: Set<String>,
        round: String,
        danceRound: Int
    ): Boolean {
        return judges.all { judgeId ->
            battlePoints[round]
                ?.get(danceRound.toString())
                ?.containsKey(judgeId) == true
        }
    }
}