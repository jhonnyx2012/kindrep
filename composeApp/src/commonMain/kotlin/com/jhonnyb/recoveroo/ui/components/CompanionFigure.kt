package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.ui.theme.AppPalette
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private const val VIEWPORT_WIDTH = 150f
private const val VIEWPORT_HEIGHT = 112.5f
private const val CENTER_X = 75f
private const val MAT_BASELINE_Y = 98f
private const val MAT_STROKE_WIDTH = 4.5f

private const val HEAD_CENTER_Y = 34.5f
private const val HEAD_RADIUS = 11.2f
private const val NECK_TOP_Y = 45.2f
private const val NECK_BOTTOM_Y = 53.8f
private const val NECK_STROKE_WIDTH = 6.5f

private const val TORSO_TOP_Y = 53.5f
private const val TORSO_BOTTOM_Y = 95.8f
private const val SHOULDER_HALF_WIDTH = 10.5f
private const val WAIST_HALF_WIDTH = 8.5f
private const val SHOULDER_ANCHOR_X_OFFSET = 9.2f
private const val SHOULDER_ANCHOR_Y = 59.5f

private const val ARM_STROKE_WIDTH = 7.6f
private const val ARM_OUTLINE_STROKE_WIDTH = 8.8f
private const val EYE_STROKE_WIDTH = 1.25f

private const val SHADOW_OFFSET_X = 1.4f
private const val SHADOW_OFFSET_Y = 1.0f

private const val WELCOME_WAVE_DURATION_MS = 1200
private const val TODAY_BREATHE_DURATION_MS = 3000
private const val CELEBRATION_PUMP_DURATION_MS = 1400

private val ArmStroke = Stroke(width = ARM_STROKE_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val ArmOutlineStroke = Stroke(width = ARM_OUTLINE_STROKE_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val EyeStroke = Stroke(width = EYE_STROKE_WIDTH, cap = StrokeCap.Round, join = StrokeJoin.Round)

enum class CompanionPose {
    Welcome,
    TodayCompanion,
    Celebration,
}

private class CompanionScratchPaths {
    val torso = Path()
    val leftArm = Path()
    val rightArm = Path()
    val eyes = Path()
}

@Immutable
private data class CompanionFramePoints(
    val bodyLift: Float,
    val leftElbow: Offset,
    val leftHand: Offset,
    val rightElbow: Offset,
    val rightHand: Offset,
    val highlightLeftArm: Boolean,
    val highlightRightArm: Boolean,
)

@Composable
fun CompanionFigure(
    pose: CompanionPose,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val paths = remember { CompanionScratchPaths() }
    val motionProgressState = rememberCompanionMotionState(pose)

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas

        val uniformScale = min(size.width / VIEWPORT_WIDTH, size.height / VIEWPORT_HEIGHT)
        val offsetX = (size.width - VIEWPORT_WIDTH * uniformScale) * 0.5f
        val offsetY = (size.height - VIEWPORT_HEIGHT * uniformScale) * 0.5f
        val motion = motionProgressState.value

        translate(left = offsetX, top = offsetY) {
            scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero) {
                val frame = evaluateCompanionFrame(pose = pose, motion = motion)
                buildTorsoPath(paths.torso, bodyLift = frame.bodyLift)
                buildArmPath(
                    path = paths.leftArm,
                    shoulder = Offset(CENTER_X - SHOULDER_ANCHOR_X_OFFSET, SHOULDER_ANCHOR_Y - frame.bodyLift),
                    elbow = frame.leftElbow,
                    hand = frame.leftHand,
                )
                buildArmPath(
                    path = paths.rightArm,
                    shoulder = Offset(CENTER_X + SHOULDER_ANCHOR_X_OFFSET, SHOULDER_ANCHOR_Y - frame.bodyLift),
                    elbow = frame.rightElbow,
                    hand = frame.rightHand,
                )
                buildEyeArcsPath(paths.eyes, bodyLift = frame.bodyLift)

                drawMatBaseline(palette = palette)

                if (pose == CompanionPose.Celebration) {
                    drawCelebrationConfetti(palette = palette, motion = motion)
                }

                translate(left = SHADOW_OFFSET_X, top = SHADOW_OFFSET_Y) {
                    drawCompanionSilhouette(
                        paths = paths,
                        bodyLift = frame.bodyLift,
                        bodyColor = palette.figureShadow,
                        leftArmColor = palette.figureShadow,
                        rightArmColor = palette.figureShadow,
                        leftArmOutlineColor = null,
                        rightArmOutlineColor = null,
                    )
                }

                drawCompanionSilhouette(
                    paths = paths,
                    bodyLift = frame.bodyLift,
                    bodyColor = palette.figureBody,
                    leftArmColor = if (frame.highlightLeftArm) palette.secondary else palette.figureBody,
                    rightArmColor = if (frame.highlightRightArm) palette.secondary else palette.figureBody,
                    leftArmOutlineColor = if (frame.highlightLeftArm) palette.figureOutline else null,
                    rightArmOutlineColor = if (frame.highlightRightArm) palette.figureOutline else null,
                )

                drawPath(path = paths.eyes, color = palette.canvas, style = EyeStroke)
            }
        }
    }
}

@Composable
private fun rememberCompanionMotionState(pose: CompanionPose): State<Float> {
    val transition = rememberInfiniteTransition(label = "companion-motion")
    val durationMillis = when (pose) {
        CompanionPose.Welcome -> WELCOME_WAVE_DURATION_MS
        CompanionPose.TodayCompanion -> TODAY_BREATHE_DURATION_MS
        CompanionPose.Celebration -> CELEBRATION_PUMP_DURATION_MS
    }
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "companion-phase",
    )
}

private fun evaluateCompanionFrame(
    pose: CompanionPose,
    motion: Float,
): CompanionFramePoints {
    val centeredWave = motion * 2f - 1f
    return when (pose) {
        CompanionPose.Welcome -> {
            val elbow = Offset(97f, 65f)
            val baseForearmLength = 21.5f
            val baseAngleRadians = -1.08f
            val waveAngleRadians = baseAngleRadians + centeredWave * 0.28f
            val wavingHand = Offset(
                x = elbow.x + cos(waveAngleRadians) * baseForearmLength,
                y = elbow.y + sin(waveAngleRadians) * baseForearmLength,
            )
            CompanionFramePoints(
                bodyLift = 0f,
                leftElbow = Offset(58.5f, 73.5f),
                leftHand = Offset(57f, 88f),
                rightElbow = elbow,
                rightHand = wavingHand,
                highlightLeftArm = false,
                highlightRightArm = true,
            )
        }

        CompanionPose.TodayCompanion -> {
            val lift = motion * 1.6f
            CompanionFramePoints(
                bodyLift = lift,
                leftElbow = Offset(55.5f, 52.5f - lift * 1.2f),
                leftHand = Offset(59.5f, 34f - lift * 1.6f),
                rightElbow = Offset(94.5f, 52.5f - lift * 1.2f),
                rightHand = Offset(90.5f, 34f - lift * 1.6f),
                highlightLeftArm = false,
                highlightRightArm = true,
            )
        }

        CompanionPose.Celebration -> {
            val lift = motion * 2.2f
            val reachSpread = centeredWave * 2.4f
            CompanionFramePoints(
                bodyLift = lift,
                leftElbow = Offset(54.5f - reachSpread * 0.4f, 51f - lift * 1.3f),
                leftHand = Offset(46f - reachSpread, 31f - lift * 2.1f),
                rightElbow = Offset(95.5f + reachSpread * 0.4f, 51f - lift * 1.3f),
                rightHand = Offset(104f + reachSpread, 31f - lift * 2.1f),
                highlightLeftArm = true,
                highlightRightArm = true,
            )
        }
    }
}

private fun buildTorsoPath(path: Path, bodyLift: Float) {
    val topY = TORSO_TOP_Y - bodyLift
    val bottomY = TORSO_BOTTOM_Y
    val shoulderCurveY = topY + 5.2f
    path.reset()
    path.moveTo(CENTER_X - WAIST_HALF_WIDTH, bottomY)
    path.lineTo(CENTER_X - SHOULDER_HALF_WIDTH, shoulderCurveY)
    path.quadraticTo(
        CENTER_X - SHOULDER_HALF_WIDTH,
        topY,
        CENTER_X - SHOULDER_HALF_WIDTH + 5f,
        topY,
    )
    path.lineTo(CENTER_X + SHOULDER_HALF_WIDTH - 5f, topY)
    path.quadraticTo(
        CENTER_X + SHOULDER_HALF_WIDTH,
        topY,
        CENTER_X + SHOULDER_HALF_WIDTH,
        shoulderCurveY,
    )
    path.lineTo(CENTER_X + WAIST_HALF_WIDTH, bottomY)
    path.close()
}

private fun buildArmPath(
    path: Path,
    shoulder: Offset,
    elbow: Offset,
    hand: Offset,
) {
    path.reset()
    path.moveTo(shoulder.x, shoulder.y)
    path.lineTo(elbow.x, elbow.y)
    path.lineTo(hand.x, hand.y)
}

private fun buildEyeArcsPath(path: Path, bodyLift: Float) {
    val eyeBaselineY = 33.8f - bodyLift
    val eyePeakY = 31.8f - bodyLift
    path.reset()
    path.moveTo(70.5f, eyeBaselineY)
    path.quadraticTo(72f, eyePeakY, 73.5f, eyeBaselineY)
    path.moveTo(76.5f, eyeBaselineY)
    path.quadraticTo(78f, eyePeakY, 79.5f, eyeBaselineY)
}

private fun DrawScope.drawMatBaseline(palette: AppPalette) {
    drawLine(
        color = palette.matFill,
        start = Offset(24f, MAT_BASELINE_Y),
        end = Offset(126f, MAT_BASELINE_Y),
        strokeWidth = MAT_STROKE_WIDTH,
        cap = StrokeCap.Round,
    )
}

private fun DrawScope.drawCompanionSilhouette(
    paths: CompanionScratchPaths,
    bodyLift: Float,
    bodyColor: Color,
    leftArmColor: Color,
    rightArmColor: Color,
    leftArmOutlineColor: Color?,
    rightArmOutlineColor: Color?,
) {
    if (leftArmOutlineColor != null) {
        drawPath(path = paths.leftArm, color = leftArmOutlineColor, style = ArmOutlineStroke)
    }
    drawPath(path = paths.leftArm, color = leftArmColor, style = ArmStroke)

    if (rightArmOutlineColor != null) {
        drawPath(path = paths.rightArm, color = rightArmOutlineColor, style = ArmOutlineStroke)
    }
    drawPath(path = paths.rightArm, color = rightArmColor, style = ArmStroke)

    drawPath(path = paths.torso, color = bodyColor, style = Fill)

    drawLine(
        color = bodyColor,
        start = Offset(CENTER_X, NECK_TOP_Y - bodyLift),
        end = Offset(CENTER_X, NECK_BOTTOM_Y - bodyLift),
        strokeWidth = NECK_STROKE_WIDTH,
        cap = StrokeCap.Round,
    )

    drawCircle(
        color = bodyColor,
        radius = HEAD_RADIUS,
        center = Offset(CENTER_X, HEAD_CENTER_Y - bodyLift),
    )
}

private fun DrawScope.drawCelebrationConfetti(
    palette: AppPalette,
    motion: Float,
) {
    val floatOffsetA = sin(motion * PI.toFloat()) * 2.4f
    val floatOffsetB = cos(motion * PI.toFloat()) * 2.0f
    val peach = palette.secondary
    val pine = palette.primary

    drawSparklePlus(center = Offset(28f, 24f - floatOffsetA), halfSize = 4.2f, color = peach, strokeWidth = 2.1f)
    drawSparklePlus(center = Offset(122f, 22f + floatOffsetB), halfSize = 4.2f, color = pine, strokeWidth = 2.1f)

    drawLine(
        color = pine.copy(alpha = 0.85f),
        start = Offset(24f, 52f + floatOffsetB),
        end = Offset(31f, 47f + floatOffsetB),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = peach.copy(alpha = 0.9f),
        start = Offset(118f, 49f - floatOffsetA),
        end = Offset(125f, 54f - floatOffsetA),
        strokeWidth = 2.4f,
        cap = StrokeCap.Round,
    )

    drawCircle(color = pine.copy(alpha = 0.78f), radius = 2.6f, center = Offset(44f, 15f + floatOffsetB))
    drawCircle(color = peach.copy(alpha = 0.85f), radius = 2.8f, center = Offset(106f, 14f - floatOffsetA))
    drawCircle(color = peach.copy(alpha = 0.72f), radius = 2.1f, center = Offset(35f, 68f - floatOffsetB))
    drawCircle(color = pine.copy(alpha = 0.72f), radius = 2.1f, center = Offset(115f, 66f + floatOffsetA))
}

private fun DrawScope.drawSparklePlus(
    center: Offset,
    halfSize: Float,
    color: Color,
    strokeWidth: Float,
) {
    drawLine(
        color = color,
        start = Offset(center.x - halfSize, center.y),
        end = Offset(center.x + halfSize, center.y),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = color,
        start = Offset(center.x, center.y - halfSize),
        end = Offset(center.x, center.y + halfSize),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
    )
}

@Preview(showBackground = true)
@Composable
private fun CompanionFigurePreview() {
    AppTheme {
        Surface(color = LocalAppPalette.current.canvas) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CompanionFigure(
                    pose = CompanionPose.Welcome,
                    modifier = Modifier.size(width = 120.dp, height = 90.dp),
                )
                CompanionFigure(
                    pose = CompanionPose.TodayCompanion,
                    modifier = Modifier.size(width = 120.dp, height = 90.dp),
                )
                CompanionFigure(
                    pose = CompanionPose.Celebration,
                    modifier = Modifier.size(width = 120.dp, height = 90.dp),
                )
            }
        }
    }
}
