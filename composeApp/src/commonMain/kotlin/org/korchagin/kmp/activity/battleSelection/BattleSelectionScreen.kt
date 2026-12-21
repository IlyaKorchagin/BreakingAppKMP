package org.korchagin.kmp.activity.battleSelection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.korchagin.module_common.Rounds
import com.korchagin.presentation.viewModel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun BattleSelectionScreen(
    onBack: () -> Unit,
    onBattleClick: () -> Unit
) {
    val mainViewModel = koinViewModel<MainViewModel>()

    val currentRound by mainViewModel.currentRoundFlow
        .collectAsState(initial = null)

    val selectedJudge by mainViewModel.selectedJudge
        .collectAsState(null)

    val tieBreakParticipants by mainViewModel.tieBreakParticipants
        .collectAsState(initial = emptyList())

    val isTieBreak = tieBreakParticipants.isNotEmpty()

    // Проверяем, перешло ли событие из отбора в баттлы.
    val isBattleRound = currentRound != null &&
            currentRound != Rounds.SELECTION

    // Переходим на экран баттла только при переходе в боевой раунд.
    LaunchedEffect(isBattleRound) {
        if (isBattleRound) {
            println("NAVIGATION: current round = $currentRound")
            onBattleClick()
        }
    }

    // Пока Firebase загружает событие или идёт отбор,
    // остаёмся на экране отбора.
    if (isTieBreak) {
        TieBreakScreen(
            mainViewModel = mainViewModel,
            onBattleClick = onBattleClick
        )
    } else if (!isBattleRound) {
        if (selectedJudge != null) {
            JudgeSelectionScreen(
                mainViewModel = mainViewModel,
                onBattleClick = onBattleClick
            )
        } else {
            UserSelectionScreen(
                mainViewModel = mainViewModel
            )
        }
    }
}