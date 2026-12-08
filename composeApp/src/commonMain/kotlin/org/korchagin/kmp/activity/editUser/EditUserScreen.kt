package org.korchagin.kmp.activity.editUser

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import breakingkmpapp.composeapp.generated.resources.Res
import breakingkmpapp.composeapp.generated.resources.airflare
import breakingkmpapp.composeapp.generated.resources.baby
import breakingkmpapp.composeapp.generated.resources.footwork
import breakingkmpapp.composeapp.generated.resources.footwork_title
import breakingkmpapp.composeapp.generated.resources.freeze_title
import breakingkmpapp.composeapp.generated.resources.ofp_title
import breakingkmpapp.composeapp.generated.resources.power_move_title
import breakingkmpapp.composeapp.generated.resources.pushups
import breakingkmpapp.composeapp.generated.resources.stretch_title
import breakingkmpapp.composeapp.generated.resources.twin
import com.korchagin.presentation.models.ElementsTab
import com.korchagin.presentation.models.HomeUiState
import com.korchagin.presentation.models.ImageWithText
import com.korchagin.presentation.viewModel.MainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.annotation.KoinExperimentalAPI
import org.korchagin.kmp.activity.userMain.homeScreen.CollapsibleProfile
import org.korchagin.kmp.activity.userMain.homeScreen.screenItems.ProfileSection
import org.korchagin.kmp.uiElements.AnimatedTabWithHorizontalPager

@OptIn(KoinExperimentalAPI::class)
@Composable
fun EditUserScreen() {
    val mainViewModel = koinViewModel<MainViewModel>()
    LaunchedEffect(Unit) {
        // Небольшая задержка — даёт layout завершиться
        delay(100)
        mainViewModel.loadData()
    }
    val clickedPupil by mainViewModel.clickedPupil.collectAsState(null)
    val pupil = clickedPupil ?: return
    val homeState by mainViewModel.homeUiState.collectAsState()

    var selectedTabIndex by remember {
        mutableIntStateOf(ElementsTab.FREEZE.ordinal)
    }

    val imageWithTexts = listOf(
        ImageWithText(
            image = painterResource(Res.drawable.baby),
            text = stringResource(Res.string.freeze_title)
        ),
        ImageWithText(
            image = painterResource(Res.drawable.airflare),
            text = stringResource(Res.string.power_move_title)
        ),
        ImageWithText(
            image = painterResource(Res.drawable.pushups),
            text = stringResource(Res.string.ofp_title)
        ),
        ImageWithText(
            image = painterResource(Res.drawable.twin),
            text = stringResource(Res.string.stretch_title),
        ),
        ImageWithText(
            image = painterResource(Res.drawable.footwork),
            text = stringResource(Res.string.footwork_title),
        )
    )
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    scope.launch {
                        mainViewModel.updatePositionsAndSave()
                        snackbarHostState.showSnackbar("Изменения сохранены")
                    }
                }
            ) {
                Text("💾")
            }
        }
    ) { padding ->
        when (val state = homeState) {

            HomeUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is HomeUiState.Content -> {

                CollapsibleProfile(
                    profileHeight = 150.dp,

                    header = { modifier ->
                        ProfileSection(
                            curPupil = pupil,
                            selectedTabIndex = selectedTabIndex,
                            modifier = modifier
                        )
                    },

                    content = {
                        AnimatedTabWithHorizontalPager(
                            freeze = state.freezes,
                            power = state.powerMoves,
                            ofp = state.ofp,
                            stretch = state.stretch,
                            footWork = state.footWork,
                            pupil = pupil,
                            tabs = imageWithTexts,
                            editMode = state.pupil.role == "admin",
                            onTabSelected = {
                                selectedTabIndex = it
                            },
                            onElementClick = {}
                        )
                    }
                )
            }
        }
    }

}



