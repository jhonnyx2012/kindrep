package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette

@Composable
fun SessionProgressSegmentsRow(
    totalExercises: Int,
    currentExerciseIndex: Int,
    barHeight: Dp,
    activeExerciseProgressProvider: () -> Float,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        for (index in 0 until totalExercises) {
            if (index == currentExerciseIndex) {
                Canvas(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .clip(RoundedCornerShape(3.dp)),
                ) {
                    drawRect(color = palette.surface)
                    val progressFraction = activeExerciseProgressProvider().coerceIn(0f, 1f)
                    if (progressFraction > 0f) {
                        drawRect(
                            color = palette.secondary,
                            size = size.copy(width = size.width * progressFraction),
                        )
                    }
                }
            } else {
                val segmentColor by animateColorAsState(
                    targetValue = if (index < currentExerciseIndex) palette.primary else palette.surface,
                    animationSpec = tween(360),
                    label = "ProgressSegmentColor",
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight)
                        .clip(RoundedCornerShape(3.dp))
                        .background(segmentColor),
                )
            }
        }
    }
}

@Preview(widthDp = 420, heightDp = 48)
@Composable
private fun SessionProgressSegmentsRowPreview() {
    AppTheme {
        SessionProgressSegmentsRow(
            totalExercises = 4,
            currentExerciseIndex = 1,
            barHeight = 5.dp,
            activeExerciseProgressProvider = { 0.45f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}
