package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhonnyb.recoveroo.domain.model.ExercisePhase
import com.jhonnyb.recoveroo.domain.model.ExerciseSide
import com.jhonnyb.recoveroo.domain.model.RoutineOverview
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_break_seconds_format
import com.jhonnyb.recoveroo.generated.resources.player_hold_seconds_suffix
import com.jhonnyb.recoveroo.generated.resources.player_left_side
import com.jhonnyb.recoveroo.generated.resources.player_reps_target_format
import com.jhonnyb.recoveroo.generated.resources.player_right_side
import com.jhonnyb.recoveroo.generated.resources.player_session_remaining_format
import com.jhonnyb.recoveroo.generated.resources.player_set_pill_format
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerState
import com.jhonnyb.recoveroo.ui.animation.ExerciseChoreographyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyCatalog
import com.jhonnyb.recoveroo.ui.animation.ExerciseCopyResources
import com.jhonnyb.recoveroo.ui.animation.ExerciseMediaKeys
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil

private const val PHASE_DISSOLVE_IN_MILLISECONDS = 950
private const val PHASE_DISSOLVE_OUT_MILLISECONDS = 750
private const val REP_ODOMETER_IN_MILLISECONDS = 720
private const val REP_ODOMETER_OUT_MILLISECONDS = 580
private const val FINAL_COUNTDOWN_WINDOW_SECONDS = 3.0f
private val ExerciseCountdownRingStroke = Stroke(width = 5.0f, cap = StrokeCap.Round)

@Composable
fun ActiveDistanceModeHud(
    state: GuidedSessionPlayerState,
    exerciseCopy: ExerciseCopyResources,
    remainingSessionSecondsProvider: () -> Int,
    remainingActiveSideSecondsProvider: () -> Float,
    isControlsOverlayVisible: Boolean = false,
    isBetweenSetsRest: Boolean = false,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val totalActiveSideSeconds = state.currentExercise.singleSideDurationSeconds.toFloat().coerceAtLeast(1f)
    val sideName = stringResource(
        if (state.currentSide == ExerciseSide.LEFT) {
            Res.string.player_left_side
        } else {
            Res.string.player_right_side
        },
    )

    val hudYieldProgressState = animateFloatAsState(
        targetValue = if (isControlsOverlayVisible) 1f else 0f,
        animationSpec = if (isControlsOverlayVisible) {
            tween(durationMillis = 460, easing = FastOutSlowInEasing)
        } else {
            tween(durationMillis = 600, delayMillis = 140, easing = FastOutSlowInEasing)
        },
        label = "HudOverlayYield",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = adaptiveMetrics.horizontalPadding),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(top = adaptiveMetrics.headerTopPadding)
                .height(adaptiveMetrics.headerRowHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(exerciseCopy.title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = adaptiveMetrics.titleFontSize,
                    lineHeight = adaptiveMetrics.titleFontSize * 1.15f,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        translationX = adaptiveMetrics.titleShiftWhenOverlayOpen.toPx() * hudYieldProgressState.value
                    },
            )
            SessionRemainingTimeText(
                remainingSessionSecondsProvider = remainingSessionSecondsProvider,
                hudYieldProgressState = hudYieldProgressState,
                adaptiveMetrics = adaptiveMetrics,
            )
        }

        ActiveSideCountdownRingSlot(
            isBetweenSetsRest = isBetweenSetsRest,
            remainingActiveSideSecondsProvider = remainingActiveSideSecondsProvider,
            totalDurationSeconds = totalActiveSideSeconds,
            hudYieldProgressState = hudYieldProgressState,
            adaptiveMetrics = adaptiveMetrics,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = adaptiveMetrics.headerTopPadding + adaptiveMetrics.headerRowHeight + 8.dp),
        )

        AnimatedVisibility(
            visible = !isBetweenSetsRest,
            enter = fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                slideInVertically(spring(dampingRatio = 0.80f, stiffness = 115f)) { it / 3 },
            exit = fadeOut(tween(320, easing = FastOutSlowInEasing)) +
                slideOutVertically(tween(360, easing = FastOutSlowInEasing)) { it / 3 },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(bottom = adaptiveMetrics.bottomHudPadding)
                .graphicsLayer {
                    val yield = hudYieldProgressState.value
                    alpha = 1f - 0.62f * yield
                    translationY = 4.dp.toPx() * yield
                },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    PhaseHeadlineRow(
                        phase = state.currentPhase,
                        phaseLabel = stringResource(exerciseCopy.phaseLabel(state.currentPhase)),
                        remainingHoldSeconds = state.remainingHoldSeconds,
                        adaptiveMetrics = adaptiveMetrics,
                    )
                    Text(
                        text = stringResource(exerciseCopy.steadyFormCue),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = adaptiveMetrics.steadyFormCueFontSize,
                            lineHeight = adaptiveMetrics.steadyFormCueLineHeight,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = palette.textPrimary.copy(alpha = if (palette.isDark) 0.88f else 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = adaptiveMetrics.phaseIndicatorDotSize + 8.dp),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (state.currentExercise.isBilateral || state.currentExercise.sets > 1) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (state.currentExercise.isBilateral) {
                                Text(
                                    text = sideName,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = adaptiveMetrics.pillFontSize,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = palette.secondary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.secondarySoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            if (state.currentExercise.sets > 1) {
                                Text(
                                    text = stringResource(
                                        Res.string.player_set_pill_format,
                                        state.currentSet,
                                        state.currentExercise.sets,
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = adaptiveMetrics.pillFontSize,
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = palette.textPrimary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.canvas.copy(alpha = 0.88f))
                                        .border(1.dp, palette.border, RoundedCornerShape(50))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    RepetitionCounterReadout(
                        currentRepetition = state.currentRepetition,
                        targetRepetitions = state.currentExercise.targetRepetitions,
                        adaptiveMetrics = adaptiveMetrics,
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionRemainingTimeText(
    remainingSessionSecondsProvider: () -> Int,
    hudYieldProgressState: State<Float>,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val remainingSeconds by remember(remainingSessionSecondsProvider) {
        derivedStateOf { remainingSessionSecondsProvider() }
    }

    Text(
        text = stringResource(
            Res.string.player_session_remaining_format,
            formatMinuteSecondDuration(remainingSeconds),
        ),
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize = adaptiveMetrics.sessionRemainingFontSize,
            fontWeight = FontWeight.SemiBold,
            fontFeatureSettings = "tnum",
        ),
        color = palette.textPrimary,
        modifier = modifier.graphicsLayer {
            val yield = hudYieldProgressState.value
            alpha = 1f - yield
            translationY = -14.dp.toPx() * yield
            val scale = 1f - 0.08f * yield
            scaleX = scale
            scaleY = scale
        },
    )
}

@Composable
private fun ActiveSideCountdownRingSlot(
    isBetweenSetsRest: Boolean,
    remainingActiveSideSecondsProvider: () -> Float,
    totalDurationSeconds: Float,
    hudYieldProgressState: State<Float>,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    modifier: Modifier = Modifier,
) {
    val hasRemainingTime by remember(remainingActiveSideSecondsProvider) {
        derivedStateOf { remainingActiveSideSecondsProvider() > 0.01f }
    }

    AnimatedVisibility(
        visible = !isBetweenSetsRest && hasRemainingTime,
        enter = fadeIn(tween(260)),
        exit = fadeOut(tween(220)),
        modifier = modifier.graphicsLayer {
            val yield = hudYieldProgressState.value
            alpha = 1f - yield
            translationY = -14.dp.toPx() * yield
            val scale = 1f - 0.08f * yield
            scaleX = scale
            scaleY = scale
        },
    ) {
        ExerciseCountdownRing(
            remainingSecondsProvider = remainingActiveSideSecondsProvider,
            totalDurationSeconds = totalDurationSeconds,
            adaptiveMetrics = adaptiveMetrics,
        )
    }
}

@Composable
private fun PhaseHeadlineRow(
    phase: ExercisePhase,
    phaseLabel: String,
    remainingHoldSeconds: Int,
    adaptiveMetrics: PlayerAdaptiveMetrics,
) {
    val palette = LocalAppPalette.current
    val indicatorColor by animateColorAsState(
        targetValue = if (phase == ExercisePhase.HOLD) palette.secondary else palette.primary,
        animationSpec = tween(420),
        label = "PhaseIndicatorColor",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(adaptiveMetrics.phaseIndicatorDotSize)
                .clip(CircleShape)
                .background(indicatorColor),
        )
        AnimatedContent(
            targetState = phaseLabel,
            transitionSpec = {
                fadeIn(tween(PHASE_DISSOLVE_IN_MILLISECONDS, easing = LinearOutSlowInEasing))
                    .togetherWith(
                        fadeOut(tween(PHASE_DISSOLVE_OUT_MILLISECONDS, easing = LinearOutSlowInEasing)),
                    )
            },
            label = "UltraSlowPhaseDissolve",
        ) { displayedLabel ->
            Text(
                text = displayedLabel,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = adaptiveMetrics.phaseHeadlineFontSize,
                    lineHeight = adaptiveMetrics.phaseHeadlineFontSize * 1.15f,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.textPrimary,
                maxLines = 1,
            )
        }
        if (phase == ExercisePhase.HOLD && remainingHoldSeconds > 0) {
            Text(
                text = stringResource(Res.string.player_hold_seconds_suffix, remainingHoldSeconds),
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = adaptiveMetrics.phaseHeadlineFontSize,
                    lineHeight = adaptiveMetrics.phaseHeadlineFontSize * 1.15f,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.secondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun RepetitionCounterReadout(
    currentRepetition: Int,
    targetRepetitions: Int,
    adaptiveMetrics: PlayerAdaptiveMetrics,
) {
    val palette = LocalAppPalette.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AnimatedContent(
            targetState = currentRepetition,
            transitionSpec = {
                (fadeIn(tween(REP_ODOMETER_IN_MILLISECONDS, easing = FastOutSlowInEasing)) +
                    slideInVertically(tween(REP_ODOMETER_IN_MILLISECONDS, easing = FastOutSlowInEasing)) { it / 2 })
                    .togetherWith(
                        fadeOut(tween(REP_ODOMETER_OUT_MILLISECONDS, easing = FastOutSlowInEasing)) +
                            slideOutVertically(tween(REP_ODOMETER_OUT_MILLISECONDS, easing = FastOutSlowInEasing)) { -it / 2 },
                    )
            },
            label = "RepetitionOdometerRoll",
        ) { displayedRep ->
            Text(
                text = displayedRep.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = adaptiveMetrics.repCounterFontSize,
                    lineHeight = adaptiveMetrics.repCounterFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = palette.textPrimary,
            )
        }
        Text(
            text = stringResource(Res.string.player_reps_target_format, targetRepetitions),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = adaptiveMetrics.repTargetFontSize,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = palette.textMuted,
        )
    }
}

@Composable
private fun ExerciseCountdownRing(
    remainingSecondsProvider: () -> Float,
    totalDurationSeconds: Float,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val safeTotal = totalDurationSeconds.coerceAtLeast(1f)
    val isFinalThreeSeconds by remember(remainingSecondsProvider, safeTotal) {
        derivedStateOf {
            remainingSecondsProvider().coerceIn(0f, safeTotal) <= FINAL_COUNTDOWN_WINDOW_SECONDS
        }
    }
    val displayedSecond by remember(remainingSecondsProvider, safeTotal) {
        derivedStateOf {
            ceil(remainingSecondsProvider().coerceIn(0f, safeTotal)).toInt().coerceAtLeast(1)
        }
    }

    val ringScaleState = animateFloatAsState(
        targetValue = if (isFinalThreeSeconds) 1.12f else 1.0f,
        animationSpec = tween(durationMillis = 340, easing = FastOutSlowInEasing),
        label = "ExerciseRingScale",
    )
    val arcColor by animateColorAsState(
        targetValue = if (isFinalThreeSeconds) palette.secondary else palette.primary,
        animationSpec = tween(durationMillis = 320),
        label = "ExerciseRingArcColor",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isFinalThreeSeconds) palette.secondary else palette.border,
        animationSpec = tween(durationMillis = 320),
        label = "ExerciseRingBorderColor",
    )
    val digitColor by animateColorAsState(
        targetValue = if (isFinalThreeSeconds) palette.secondary else palette.textPrimary,
        animationSpec = tween(durationMillis = 320),
        label = "ExerciseRingDigitColor",
    )

    val beatPulseAnimatable = remember { Animatable(1f) }
    val beatPopAnimatable = remember { Animatable(1f) }
    LaunchedEffect(isFinalThreeSeconds, displayedSecond) {
        if (isFinalThreeSeconds && displayedSecond in 1..3) {
            beatPulseAnimatable.snapTo(0f)
            beatPopAnimatable.snapTo(1.10f)
            launch {
                beatPulseAnimatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 880, easing = FastOutSlowInEasing),
                )
            }
            beatPopAnimatable.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            )
        } else {
            beatPulseAnimatable.snapTo(1f)
            beatPopAnimatable.snapTo(1f)
        }
    }

    Box(
        modifier = modifier
            .size(adaptiveMetrics.countdownRingSize)
            .graphicsLayer {
                val scale = ringScaleState.value * beatPopAnimatable.value
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center,
    ) {
        if (isFinalThreeSeconds) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val pulseProgress = beatPulseAnimatable.value
                if (pulseProgress < 0.99f) {
                    val baseRadius = size.minDimension / 2f
                    val pulseRadius = baseRadius + 10.dp.toPx() * pulseProgress
                    drawCircle(
                        color = palette.secondary.copy(alpha = 0.36f * (1f - pulseProgress)),
                        radius = pulseRadius,
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(palette.canvas.copy(alpha = 0.88f))
                .border(1.dp, borderColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
            ) {
                val clampedRemaining = remainingSecondsProvider().coerceIn(0f, safeTotal)
                val sweepFraction = if (clampedRemaining <= FINAL_COUNTDOWN_WINDOW_SECONDS) {
                    (clampedRemaining / FINAL_COUNTDOWN_WINDOW_SECONDS).coerceIn(0f, 1f)
                } else {
                    (clampedRemaining / safeTotal).coerceIn(0f, 1f)
                }
                drawArc(
                    color = palette.matFill,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = ExerciseCountdownRingStroke,
                )
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * sweepFraction,
                    useCenter = false,
                    style = ExerciseCountdownRingStroke,
                )
            }
            Text(
                text = if (isFinalThreeSeconds) {
                    displayedSecond.toString()
                } else {
                    stringResource(Res.string.player_break_seconds_format, displayedSecond)
                },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = if (isFinalThreeSeconds) {
                        adaptiveMetrics.countdownRingFinalFontSize
                    } else {
                        adaptiveMetrics.countdownRingRegularFontSize
                    },
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = digitColor,
            )
        }
    }
}

private fun formatMinuteSecondDuration(totalSeconds: Int): String {
    val clampedSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = clampedSeconds / 60
    val seconds = clampedSeconds % 60
    val paddedSeconds = if (seconds < 10) "0$seconds" else seconds.toString()
    return "$minutes:$paddedSeconds"
}

@Preview(widthDp = 874, heightDp = 402, showBackground = true)
@Composable
private fun ActiveDistanceModeHudPreview() {
    AppTheme {
        ActiveDistanceModeHud(
            state = GuidedSessionPlayerState(
                routineName = RoutineOverview.sampleLowerBackRecovery().name,
                exercises = ExerciseChoreographyCatalog.sampleLowerBackSessionExercises(),
                currentExerciseIndex = 1,
            ),
            exerciseCopy = ExerciseCopyCatalog.resolve(ExerciseMediaKeys.BIRD_DOG),
            remainingSessionSecondsProvider = { 462 },
            remainingActiveSideSecondsProvider = { 2.4f },
        )
    }
}
