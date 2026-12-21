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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import org.korchagin.kmp.helper.setPositionBackgroundColor
import org.korchagin.kmp.theme.colors.LocalAppColors

@Composable
fun JudgeSelectionScreen(
    mainViewModel: MainViewModel,
    onBattleClick: () -> Unit
) {
    val eventsParticipants by
    mainViewModel.currentEventParticipants.collectAsState()

    val selectedJudge by
    mainViewModel.selectedJudge.collectAsState(null)

    val currentEvent by
    mainViewModel.currentEvent.collectAsState(initial = null)

    val group by
    mainViewModel.currentSelectionGroup.collectAsState(emptyList())

    val isCurrentSelectionGroupComplete by
    mainViewModel.isCurrentSelectionGroupComplete.collectAsState(false)

    val isLastGroup by
    mainViewModel.isLastSelectionGroup.collectAsState(false)

    val coroutineScope = rememberCoroutineScope()

    val colors = LocalAppColors.current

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

        // Компактная шапка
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
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column(
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Судья:",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedJudge?.name ?: "Не выбран",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Номинация: ${currentEvent?.currentNominationId ?: "—"}",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Участников: ${eventsParticipants.size}",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }


            }
        }

        // Четыре участника текущей группы
        itemsIndexed(
            items = group,
            key = { _, pupil -> pupil.userId }
        ) { index, pupil ->

            val sliderValue = currentEvent
                ?.participants
                ?.get(pupil.userId)
                ?.selectionPoints
                ?.get(selectedJudge?.id)
                ?.toFloat()
                ?: 0f

            val positionColor = setPositionBackgroundColor(index)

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

                    // Аватар, имя и оценка
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = pupil.avatar,
                            contentDescription = pupil.name,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(colors.arenaBackground)
                                .border(
                                    width = 2.dp,
                                    color = positionColor,
                                    shape = CircleShape
                                ),
                            contentScale = ContentScale.Crop
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = pupil.name,
                                color = colors.arenaDark,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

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
                                    horizontal = 10.dp,
                                    vertical = 6.dp
                                )
                        ) {
                            val scoreTenths = (sliderValue * 10).toInt()

                            Text(
                                text = "${scoreTenths / 10}.${scoreTenths % 10}",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    // Оценка судьи

                    Slider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(32.dp),
                        value = sliderValue,
                        onValueChange = { newValue ->
                            mainViewModel.setSelectionPoints(
                                pupil.userId,
                                newValue
                            )
                        },
                        valueRange = 0f..10f,
                        steps = 19,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.arenaOrange,
                            activeTrackColor = colors.arenaTeal,
                            inactiveTrackColor =
                                colors.arenaTeal.copy(alpha = 0.18f),
                            activeTickColor = Color.White,
                            inactiveTickColor =
                                colors.arenaTeal.copy(alpha = 0.3f)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(start = 8.dp),
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {
                        Text("0", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("5", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("10", fontSize = 14.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Кнопка перехода
        item {
            if (isCurrentSelectionGroupComplete) {
                Spacer(Modifier.height(10.dp))

                Button(
                    onClick = {
                        coroutineScope.launch {
                            val saved = mainViewModel.sendSelectionResult()

                            if (!saved) {
                                println("Не удалось сохранить оценки")
                                return@launch
                            }

                            if (isLastGroup) {
                                println("START BATTLE: nomination participants = ${eventsParticipants.size}")
                                println("PARTICIPANTS: ${eventsParticipants.map { it.name }}")

                                mainViewModel.startFirstRound(
                                    participants = eventsParticipants
                                )
                            } else {
                                mainViewModel.nextSelectionGroup()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLastGroup) {
                            colors.arenaOrange
                        } else {
                            colors.arenaTeal
                        }
                    )
                ) {
                    Text(
                        text = if (isLastGroup) {
                            "СФОРМИРОВАТЬ СЕТКУ"
                        } else {
                            "СЛЕДУЮЩАЯ ЧЕТВЁРКА"
                        },
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    )
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3DF)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "!",
                            color = colors.arenaOrange,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )

                        Spacer(Modifier.width(9.dp))

                        Text(
                            text = "Выставьте оценки всем участникам группы",
                            color = colors.arenaDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
