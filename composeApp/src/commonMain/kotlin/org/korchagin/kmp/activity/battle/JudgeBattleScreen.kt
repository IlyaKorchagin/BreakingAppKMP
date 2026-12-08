package org.korchagin.kmp.activity.battle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.korchagin.module_common.Rounds
import com.korchagin.presentation.models.battle.BattleResult
import com.korchagin.presentation.viewModel.MainViewModel
import org.korchagin.kmp.activity.battle.components.BattleHeader
import org.korchagin.kmp.activity.battle.components.BattleParticipantCard
import org.korchagin.kmp.activity.battle.components.BattleVsBadge
import org.korchagin.kmp.activity.battle.components.CompetitorScoreCard
import org.korchagin.kmp.activity.battle.components.WinnerCard
import org.korchagin.kmp.activity.battle.utils.getRoundTitle
import org.korchagin.kmp.theme.colors.LocalAppColors
import org.korchagin.kmp.utils.rememberProtocolOpener
import team.platforma.infoteam.theme.typography.FontWeights
import team.platforma.infoteam.theme.typography.Typography

@Composable
fun JudgeBattleScreen(
    mainViewModel: MainViewModel,
    onBackToEvents: () -> Unit
) {

    // ---------------------------------------------------------
    // SCORE STATE
    // ---------------------------------------------------------

    var firstBboyPower by remember { mutableStateOf(0) }
    var secondBboyPower by remember { mutableStateOf(0) }

    var firstBboyMusicality by remember { mutableStateOf(0) }
    var secondBboyMusicality by remember { mutableStateOf(0) }

    var firstBboyCreativity by remember { mutableStateOf(0) }
    var secondBboyCreativity by remember { mutableStateOf(0) }

    val pairs by mainViewModel.currentRoundPairs.collectAsState()

    val currentPairIndex by
    mainViewModel.currentPairIndex.collectAsState(initial = 0)

    val isCurrentBattleComplete by
    mainViewModel.isCurrentBattleComplete.collectAsState(initial = false)

    val isFullBattleRoundComplete by
    mainViewModel.isFullBattleRoundComplete.collectAsState(false)

    val currentRound by mainViewModel.currentRound.collectAsState()

    val event by mainViewModel.currentEvent.collectAsState(initial = null)
    val openProtocol = rememberProtocolOpener()

    // ---------------------------------------------------------
    // OTHER STATE
    // ---------------------------------------------------------

    val winner by
    mainViewModel.winner.collectAsState()


    // ---------------------------------------------------------
    // RESET SLIDERS WHEN PAIR CHANGES
    // ---------------------------------------------------------

    LaunchedEffect(currentRound, currentPairIndex) {

        firstBboyPower = 0
        firstBboyMusicality = 0
        firstBboyCreativity = 0

        secondBboyPower = 0
        secondBboyMusicality = 0
        secondBboyCreativity = 0
    }

    if (
        pairs.isEmpty() &&
        currentRound == Rounds.BIG_FINAL &&
        winner != null
    ) {
        val protocolUrl = event?.protocolUrl.orEmpty()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Соревнования завершены!",
                style = Typography.text3xl(
                    weights = FontWeights.SemiBold
                )
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Победитель — ${winner?.name}",
                style = Typography.text2xl(
                    weights = FontWeights.SemiBold
                )
            )

            Spacer(Modifier.height(24.dp))

            if (protocolUrl.isNotBlank()) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        openProtocol(protocolUrl)
                    }
                ) {
                    Text("Посмотреть протокол")
                }
            } else {
                Text("Протокол формируется...")
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = onBackToEvents
            ) {
                Text("К событиям")
            }
        }

        return
    }


    // -----------------------------------------------------
    // CURRENT PAIR
    // -----------------------------------------------------

    val pair = pairs.getOrNull(currentPairIndex)


    if (pair != null) {

        val colors = LocalAppColors.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.backgroundGradientStart,
                            colors.backgroundGradientEnd
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // HEADER
            BattleHeader(
                round = getRoundTitle(
                    mainViewModel.currentRound.value.name
                ),
                pairNumber = currentPairIndex + 1,
                totalPairs = pairs.size
            )

            // PARTICIPANTS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BattleParticipantCard(
                    participant = pair.left,
                    accentColor = Color(0xFF3299F2),
                    modifier = Modifier.weight(1f)
                )

                BattleVsBadge()

                BattleParticipantCard(
                    participant = pair.right,
                    accentColor = Color(0xFFFF654F),
                    modifier = Modifier.weight(1f)
                )
            }

            // SCORES
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                CompetitorScoreCard(
                    name = "BLUE",
                    accentColor = Color(0xFF3299F2),
                    power = firstBboyPower,
                    onPowerChange = { firstBboyPower = it },
                    musicality = firstBboyMusicality,
                    onMusicalityChange = { firstBboyMusicality = it },
                    creativity = firstBboyCreativity,
                    onCreativityChange = { firstBboyCreativity = it },
                    modifier = Modifier.weight(1f)
                )

                CompetitorScoreCard(
                    name = "RED",
                    accentColor = Color(0xFFF05252),
                    power = secondBboyPower,
                    onPowerChange = { secondBboyPower = it },
                    musicality = secondBboyMusicality,
                    onMusicalityChange = { secondBboyMusicality = it },
                    creativity = secondBboyCreativity,
                    onCreativityChange = { secondBboyCreativity = it },
                    modifier = Modifier.weight(1f)
                )
            }

            val firstTotal = firstBboyPower +
                    firstBboyMusicality +
                    firstBboyCreativity

            val secondTotal = secondBboyPower +
                    secondBboyMusicality +
                    secondBboyCreativity

            val winnerName = when {
                firstTotal > secondTotal -> pair.left.name
                secondTotal > firstTotal -> pair.right.name
                else -> "НИЧЬЯ"
            }

            WinnerCard(
                winnerName = winnerName,
                leftScore = firstTotal,
                rightScore = secondTotal
            )

            Spacer(modifier = Modifier.weight(1f))

            // ACTION
            if (!isCurrentBattleComplete) {

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    onClick = {
                        val pairId = listOf(
                            pair.left.userId,
                            pair.right.userId
                        )
                            .sorted()
                            .joinToString("_")

                        val result = BattleResult(
                            pairId = pairId,
                            left = pair.left,
                            right = pair.right,
                            leftScore = firstBboyPower +
                                    firstBboyMusicality +
                                    firstBboyCreativity,
                            rightScore = secondBboyPower +
                                    secondBboyMusicality +
                                    secondBboyCreativity
                        )

                        mainViewModel.addBattleResult(result)
                    }
                ) {
                    Text("ПОДТВЕРДИТЬ РЕЗУЛЬТАТ")
                }

            } else {

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    onClick = {
                        if (!isFullBattleRoundComplete) {
                            mainViewModel.nextPair()
                        } else {
                            mainViewModel.buildNextRound()
                        }
                    }
                ) {
                    Text(
                        if (!isFullBattleRoundComplete)
                            "СЛЕДУЮЩАЯ ПАРА"
                        else
                            "СЛЕДУЮЩИЙ РАУНД"
                    )
                }
            }
        }
    } else {

        CircularProgressIndicator()
    }
}