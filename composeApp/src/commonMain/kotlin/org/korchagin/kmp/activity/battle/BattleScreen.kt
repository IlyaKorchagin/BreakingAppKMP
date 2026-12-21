package org.korchagin.kmp.activity.battle


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.korchagin.presentation.viewModel.MainViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.korchagin.kmp.theme.colors.LocalAppColors


@OptIn(KoinExperimentalAPI::class)
@Composable
fun BattleScreen(
    onBack: () -> Unit,
    onBackToEvents: () -> Unit
) {

    val mainViewModel = koinViewModel<MainViewModel>()

    val isSelectionComplete by
    mainViewModel.isSelectionComplete.collectAsState(false)

    val selectedJudge by
    mainViewModel.selectedJudge.collectAsState(null)

    /*val eventsParticipants by
    mainViewModel.currentEventParticipants.collectAsState()*/

    val colors = LocalAppColors.current

    /*LaunchedEffect(isSelectionComplete) {
        if (isSelectionComplete) {
            mainViewModel.startFirstRound(eventsParticipants)
        }
    }*/


    // ---------------------------------------------------------
    // WAIT FOR SELECTION
    // ---------------------------------------------------------

    if (!isSelectionComplete) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (selectedJudge != null) {
        JudgeBattleScreen(mainViewModel, onBackToEvents, colors)
    } else {
        SpectatorBattleScreen(mainViewModel, onBackToEvents, colors)
    }
}
