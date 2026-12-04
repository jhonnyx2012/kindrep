package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.ui.animation.COMPANION_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.COMPANION_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.CompanionScratchPaths
import com.jhonnyb.recoveroo.ui.animation.TODAY_COMPANION_VIEWPORT_HEIGHT
import com.jhonnyb.recoveroo.ui.animation.TODAY_COMPANION_VIEWPORT_WIDTH
import com.jhonnyb.recoveroo.ui.animation.drawCompanionScene
import com.jhonnyb.recoveroo.ui.animation.evaluateCompanionFrame
import com.jhonnyb.recoveroo.ui.animation.resolveCompanionColors
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlin.math.PI
import kotlin.math.min

private const val TWO_PI = (PI * 2.0).toFloat()
private const val WELCOME_CYCLE_DURATION_MS = 2400
private const val TODAY_BREATHE_CYCLE_DURATION_MS = 4200
private const val CELEBRATION_CYCLE_DURATION_MS = 1600
private const val EMPTY_CYCLE_DURATION_MS = 3200

enum class CompanionPose {
    Welcome,
    TodayCompanion,
    Celebration,
    Empty,
}

@Composable
fun CompanionFigure(
    pose: CompanionPose,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val colors = remember(palette, pose) { resolveCompanionColors(palette = palette, pose = pose) }
    val paths = remember { CompanionScratchPaths() }
    val phaseState = rememberCompanionPhaseState(pose)

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas

        val viewportWidth = if (pose == CompanionPose.TodayCompanion) {
            TODAY_COMPANION_VIEWPORT_WIDTH
        } else {
            COMPANION_VIEWPORT_WIDTH
        }
        val viewportHeight = if (pose == CompanionPose.TodayCompanion) {
            TODAY_COMPANION_VIEWPORT_HEIGHT
        } else {
            COMPANION_VIEWPORT_HEIGHT
        }
        val uniformScale = min(size.width / viewportWidth, size.height / viewportHeight)
        val offsetX = (size.width - viewportWidth * uniformScale) * 0.5f
        val offsetY = (size.height - viewportHeight * uniformScale) * 0.5f
        val phaseRadians = phaseState.value

        translate(left = offsetX, top = offsetY) {
            scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero) {
                val frame = evaluateCompanionFrame(pose = pose, phaseRadians = phaseRadians)
                drawCompanionScene(
                    pose = pose,
                    frame = frame,
                    paths = paths,
                    colors = colors,
                )
            }
        }
    }
}

@Composable
private fun rememberCompanionPhaseState(pose: CompanionPose): State<Float> {
    val transition = rememberInfiniteTransition(label = "companion-cycle")
    val durationMillis = when (pose) {
        CompanionPose.Welcome -> WELCOME_CYCLE_DURATION_MS
        CompanionPose.TodayCompanion -> TODAY_BREATHE_CYCLE_DURATION_MS
        CompanionPose.Celebration -> CELEBRATION_CYCLE_DURATION_MS
        CompanionPose.Empty -> EMPTY_CYCLE_DURATION_MS
    }
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = TWO_PI,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "companion-phase-radians",
    )
}

@Preview(showBackground = true)
@Composable
private fun CompanionFigurePreview() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CompanionFigureThemeShowcase(darkTheme = false)
        CompanionFigureThemeShowcase(darkTheme = true)
    }
}

@Composable
private fun CompanionFigureThemeShowcase(darkTheme: Boolean) {
    AppTheme(darkTheme = darkTheme) {
        Surface(
            color = LocalAppPalette.current.canvas,
            shape = RoundedCornerShape(14.dp),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CompanionFigure(
                    pose = CompanionPose.Welcome,
                    modifier = Modifier.size(width = 124.dp, height = 100.dp),
                )
                CompanionFigure(
                    pose = CompanionPose.TodayCompanion,
                    modifier = Modifier.size(width = 124.dp, height = 100.dp),
                )
                CompanionFigure(
                    pose = CompanionPose.Celebration,
                    modifier = Modifier.size(width = 124.dp, height = 100.dp),
                )
                CompanionFigure(
                    pose = CompanionPose.Empty,
                    modifier = Modifier.size(width = 124.dp, height = 100.dp),
                )
            }
        }
    }
}
