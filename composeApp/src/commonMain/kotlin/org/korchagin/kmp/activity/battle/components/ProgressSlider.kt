package org.korchagin.kmp.activity.battle.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.korchagin.kmp.theme.colors.LocalAppColors

@Composable
fun ProgressSlider(
    progress: Int,
    onProgressChange: (Int) -> Unit,
    title: String,
    unit: String = "%",
    maxValue: Int = 100
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = LocalAppColors.current.textDefault,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = if (unit == "%") {
                    "$progress%"
                } else {
                    "$progress $unit"
                },
                color = LocalAppColors.current.textDefault,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = progress.toFloat()
                .coerceIn(0f, maxValue.toFloat()),
            onValueChange = {
                onProgressChange(it.toInt())
            },
            valueRange = 0f..maxValue.toFloat(),
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            colors = SliderDefaults.colors(
                thumbColor = LocalAppColors.current.mainGreen,
                activeTrackColor = LocalAppColors.current.mainGreen,
                inactiveTrackColor = Color(0xFF394651)
            )
        )
    }
}