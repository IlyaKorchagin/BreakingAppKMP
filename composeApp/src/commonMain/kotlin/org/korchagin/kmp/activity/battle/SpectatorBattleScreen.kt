
package org.korchagin.kmp.activity.battle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korchagin.module_common.Rounds
import com.korchagin.presentation.viewModel.MainViewModel
import org.korchagin.kmp.activity.battle.components.BattleHeader
import org.korchagin.kmp.activity.battle.components.BattleParticipantCard
import org.korchagin.kmp.activity.battle.components.BattleVsBadge
import org.korchagin.kmp.activity.battle.components.JudgeResultsRow
import org.korchagin.kmp.activity.battle.utils.getRoundTitle
import org.korchagin.kmp.theme.colors.LocalAppColors
import org.korchagin.kmp.utils.rememberProtocolOpener

@Composable
fun SpectatorBattleScreen(
    mainViewModel: MainViewModel,
    onBackToEvents: () -> Unit
) {
    val pairs by mainViewModel.currentRoundPairs.collectAsState()

    val currentPairIndexForUser by
    mainViewModel.currentPairIndexForUser.collectAsState(initial = 0)

    val event by mainViewModel.currentEvent.collectAsState(initial = null)

    val currentRound by
    mainViewModel.currentRound.collectAsState()

    val winner by mainViewModel.winner.collectAsState()

    val pair = pairs.getOrNull(currentPairIndexForUser)

    val colors = LocalAppColors.current

    val openProtocol = rememberProtocolOpener()

// Турнир действительно завершён
    // Турнир действительно завершён
    if (
        currentRound == Rounds.BIG_FINAL &&
        pairs.isEmpty() &&
        winner != null
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.backgroundGradientStart,
                            colors.backgroundGradientEnd
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Соревнования завершены!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "Победитель: ${winner?.name}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                val protocolUrl = event?.protocolUrl

                if (!protocolUrl.isNullOrBlank()) {
                    Button(
                        onClick = {
                            openProtocol(protocolUrl)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(8.dp))

                        Text("Посмотреть протокол")
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.width(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )

                        Text(
                            text = "Протокол формируется...",
                            color = Color.White
                        )
                    }
                }

                OutlinedButton(
                    onClick = onBackToEvents
                ) {
                    Icon(
                        imageVector = Icons.Default.Event,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text("К событиям")
                }
            }
        }

        return
    }

    if (pair != null) {

        val judgeResults = event?.let {
            mainViewModel.getJudgeResults(
                pair = pair,
                event = it,
                round = currentRound
            )
        }.orEmpty()

        LazyColumn(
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            item {
                BattleHeader(
                    round = getRoundTitle(currentRound.name),
                    pairNumber = currentPairIndexForUser + 1,
                    totalPairs = pairs.size
                )
            }

            item {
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
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Решение судей",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF263746)
                        )

                        if (judgeResults.isEmpty()) {
                            Text(
                                text = "Ожидаем решения судей...",
                                fontSize = 14.sp,
                                color = Color(0xFF263746).copy(alpha = 0.65f)
                            )
                        } else {
                            JudgeResultsRow(
                                judgeResults = judgeResults,
                                left = pair.left,
                                right = pair.right,
                                judgeCount = event?.judges?.size ?: 0
                            )
                        }
                    }
                }
            }
        }

    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}
