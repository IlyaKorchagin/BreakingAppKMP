package org.korchagin.kmp.uiElements

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
fun CustomProgressBar(
    modifier: Modifier,
    backgroundColor: Color,
    foregroundColor: Brush,
    percent: Int,
    isShownText: Boolean,
    unit: String = "%"
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(percent) {
        animatedProgress.animateTo(
            targetValue = percent.coerceIn(0, 100).toFloat(),
            animationSpec = tween(durationMillis = 2000)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress.value / 100f)
                .matchParentSize()
                .background(foregroundColor)
        )

        if (isShownText && percent > 0) {
            Text(
                text = "$percent$unit",
                modifier = Modifier.align(Alignment.Center),
                fontSize = 13.sp,
                color = Color.Black
            )
        }
    }
}