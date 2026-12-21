
package org.korchagin.kmp.activity.battleSelection

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.korchagin.presentation.viewModel.MainViewModel
import kotlinx.coroutines.launch
import org.korchagin.kmp.theme.colors.LocalAppColors

@Composable
fun TieBreakScreen(
    mainViewModel: MainViewModel,
    onBattleClick: () -> Unit
) {
    val participants by mainViewModel.tieBreakParticipants.collectAsState()
    val slots by mainViewModel.tieBreakSlots.collectAsState()

    val selectedJudge by
    mainViewModel.selectedJudge.collectAsState(null)

    val currentEvent by
    mainViewModel.currentEvent.collectAsState(initial = null)

    val colors = LocalAppColors.current
    val scope = rememberCoroutineScope()

    // Локальные оценки текущего судьи.
    val scores = remember {
        mutableStateMapOf<String, Int>()
    }

    // Загружаем уже сохранённые оценки, если судья возвращается на экран.
    LaunchedEffect(participants, selectedJudge?.id, currentEvent?.id) {
        scores.clear()

        val judgeId = selectedJudge?.id
            ?.removePrefix("judge_")
            ?: return@LaunchedEffect

        participants.forEach { participant ->
            val savedScore = currentEvent
                ?.participants
                ?.get(participant.userId)
                ?.battlePoints
                ?.get("SELECTION_TIE_BREAK")
                ?.get("1")
                ?.get(judgeId)

            if (savedScore != null) {
                scores[participant.userId] = savedScore
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.arenaBackground),
        contentPadding = PaddingValues(
            horizontal = 12.dp,
            vertical = 10.dp
        ),
        verticalArrangement = Arrangement.spacedBy(9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                colors.arenaDark,
                                Color(0xFF087F83),
                                colors.arenaTeal
                            )
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "ПЕРЕБАТЛОВКА",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Судья: ${selectedJudge?.name ?: "Не выбран"}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Проходят",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )

                    Text(
                        text = "$slots из ${participants.size}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        items(
            items = participants,
            key = { it.userId }
        ) { participant ->

            val score = scores[participant.userId] ?: 0

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = participant.avatar,
                            contentDescription = participant.name,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.arenaBackground)
                                .border(
                                    2.dp,
                                    colors.arenaTeal,
                                    CircleShape
                                ),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = participant.name,
                            modifier = Modifier.weight(1f),
                            color = colors.arenaDark,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            colors.arenaTeal,
                                            Color(0xFF087F83)
                                        )
                                    ),
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                )
                        ) {
                            Text(
                                text = score.toString(),
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Slider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                        value = score.toFloat(),
                        onValueChange = { newValue ->
                            scores[participant.userId] =
                                newValue.toInt()
                        },
                        valueRange = 0f..10f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.arenaOrange,
                            activeTrackColor = colors.arenaTeal,
                            inactiveTrackColor =
                                colors.arenaTeal.copy(alpha = 0.18f)
                        )
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0", color = Color.Gray, fontSize = 13.sp)
                        Text("5", color = Color.Gray, fontSize = 13.sp)
                        Text("10", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            }
        }

        item {
            val allScored = participants.isNotEmpty() &&
                    scores.size == participants.size

            Button(
                onClick = {
                    scope.launch {
                        for (participant in participants) {
                            val score = scores[participant.userId]
                                ?: return@launch

                            val saved = mainViewModel.setTieBreakScore(
                                userId = participant.userId,
                                score = score
                            )

                            if (!saved) {
                                println("Не удалось сохранить оценку: ${participant.name}")
                                return@launch
                            }
                        }

                        // После сохранения оценок запускаем завершение перебатловки.
                        mainViewModel.finishTieBreak {
                            onBattleClick()
                        }
                    }
                },
                enabled = allScored && selectedJudge != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.arenaOrange
                )
            ) {
                Text(
                    text = "СОХРАНИТЬ ОЦЕНКИ",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            if (!allScored) {
                Text(
                    text = "Выставьте оценки всем участникам",
                    color = colors.arenaDark,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
