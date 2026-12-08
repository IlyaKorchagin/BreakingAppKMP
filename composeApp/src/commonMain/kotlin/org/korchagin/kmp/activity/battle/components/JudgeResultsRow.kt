
package org.korchagin.kmp.activity.battle.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.korchagin.presentation.models.JudgeResult
import com.korchagin.presentation.models.battle.EventParticipants
import org.korchagin.kmp.theme.colors.LocalAppColors


@Composable
fun JudgeResultsRow(
    judgeResults: List<JudgeResult>,
    left: EventParticipants,
    right: EventParticipants,
    judgeCount: Int
) {
    val colors = LocalAppColors.current

    val leftVotes = judgeResults.count {
        it.isVoted && it.winnerId == left.userId
    }

    val rightVotes = judgeResults.count {
        it.isVoted && it.winnerId == right.userId
    }

    val votedCount = judgeResults.count { it.isVoted }

    val allVoted = votedCount == judgeCount && judgeCount > 0

    val winnerText = when {
        !allVoted ->
            "Ожидаем голоса: $votedCount из $judgeCount"

        leftVotes > rightVotes ->
            "Победитель: ${left.name}"

        rightVotes > leftVotes ->
            "Победитель: ${right.name}"

        else -> "Ничья"
    }

    val winnerColor = when {
        !allVoted -> Color.Gray
        leftVotes > rightVotes -> Color(0xFF3299F2)
        rightVotes > leftVotes -> Color(0xFFFF654F)
        else -> Color.Gray
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // Все судьи события
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            judgeResults.forEach { judgeResult ->

                val resultColor = when {
                    !judgeResult.isVoted -> Color(0xFFB0B8C1)
                    judgeResult.winnerId == left.userId ->
                        Color(0xFF3299F2)
                    judgeResult.winnerId == right.userId ->
                        Color(0xFFFF654F)
                    else -> Color.Gray
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.backgroundGradientEnd.copy(
                            alpha = 0.35f
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = judgeResult.judgeName,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textDefault,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(resultColor)
                        )
                    }
                }
            }
        }

        // Итог голосования
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = winnerColor.copy(alpha = 0.10f)
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 0.dp
            ),
            border = BorderStroke(
                1.dp,
                winnerColor.copy(alpha = 0.25f)
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = winnerText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = winnerColor,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
