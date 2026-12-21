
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korchagin.presentation.models.battle.EventParticipants
import com.korchagin.presentation.models.battle.isComplete
import com.korchagin.presentation.viewModel.MainViewModel
import org.korchagin.kmp.theme.colors.Colors
import org.korchagin.kmp.theme.colors.LocalAppColors


@Composable
fun UserSelectionScreen(mainViewModel: MainViewModel) {
    val currentEvent by mainViewModel.currentEvent.collectAsState(initial = null)
    val groups by mainViewModel.allSelectionGroups.collectAsState(emptyList())

    val colors = LocalAppColors.current

    val judgeIds = remember(
        currentEvent?.currentNominationId,
        currentEvent?.nominationConfig
    ) {
        currentEvent
            ?.nominationConfig
            ?.get(currentEvent?.currentNominationId)
            ?.judges
            ?.filterValues { it }
            ?.keys
            ?.map { it.removePrefix("judge_") }
            ?.toSet()
            ?: emptySet()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.arenaBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    text = "ОТБОР",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.arenaGreen,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "Сетка участников",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.arenaDark
                )

                Text(
                    text = "${groups.size} групп · ${groups.sumOf { it.size }} участников",
                    fontSize = 13.sp,
                    color = colors.arenaMuted
                )
            }
        }

        itemsIndexed(groups) { index, group ->
            val isCurrent = index == currentEvent?.currentSelectionGroup

            val isFinished = group.all { participant ->
                participant.isComplete(judgeIds)
            }

            if (!isFinished || isCurrent) {
                SelectionGroupCard(
                    groupNumber = index + 1,
                    group = group,
                    isCurrent = isCurrent,
                    isFinished = isFinished,
                    colors = colors
                )
            }
        }
    }
}

@Composable
private fun SelectionGroupCard(
    groupNumber: Int,
    group: List<EventParticipants>,
    isCurrent: Boolean,
    isFinished: Boolean,
    colors: Colors
) {
    val colors = LocalAppColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isCurrent) {
                    Modifier.border(
                        width = 2.dp,
                        color = colors.arenaGreen,
                        shape = RoundedCornerShape(18.dp)
                    )
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isCurrent) 4.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCurrent) colors.arenaGreen else colors.arenaDark
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = groupNumber.toString(),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Группа $groupNumber",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.arenaDark
                    )

                    Text(
                        text = "${group.size} участника",
                        fontSize = 12.sp,
                        color = colors.arenaMuted
                    )
                }

                when {
                    isCurrent -> StatusLabel(
                        text = "СЕЙЧАС",
                        background = colors.arenaGreen
                    )

                    isFinished -> StatusLabel(
                        text = "ЗАВЕРШЕНА",
                        background = Color(0xFFE8F5F1),
                        textColor = Color(0xFF238568)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            group.forEachIndexed { index, item ->
                val pupil = item
                SelectionParticipantRow(
                    name = pupil.name,
                    score = pupil.selectionPoints.values.sum(),
                    colors = colors
                )

                if (index != group.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun SelectionParticipantRow(
    name: String,
    score: Double,
    colors: Colors
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF6F8F9))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFFDCEEEF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "?",
                color = colors.arenaGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(Modifier.width(10.dp))

        Text(
            text = name,
            modifier = Modifier.weight(1f),
            color = colors.arenaDark,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = if (score > 0) {
                score.toInt().toString()
            } else {
                "—"
            },
            color = if (score > 0) colors.arenaGreen else colors.arenaMuted,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun StatusLabel(
    text: String,
    background: Color,
    textColor: Color = Color.White
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .padding(horizontal = 9.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}
