package com.jhonnyb.recoveroo.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jhonnyb.recoveroo.generated.resources.Res
import com.jhonnyb.recoveroo.generated.resources.player_ambient_short_off
import com.jhonnyb.recoveroo.generated.resources.player_ambient_short_on
import com.jhonnyb.recoveroo.generated.resources.player_exit_session_description
import com.jhonnyb.recoveroo.generated.resources.player_info_action
import com.jhonnyb.recoveroo.generated.resources.player_next_action
import com.jhonnyb.recoveroo.generated.resources.player_pause_action
import com.jhonnyb.recoveroo.generated.resources.player_previous_action
import com.jhonnyb.recoveroo.generated.resources.player_resume_action
import com.jhonnyb.recoveroo.presentation.player.GuidedSessionPlayerIntent
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import org.jetbrains.compose.resources.stringResource

private val HeroTransportButtonSize = 120.dp
private val SecondaryTransportButtonSize = 84.dp
private val CenterTransportSpacing = 36.dp
private const val SPRING_POP_STIFFNESS = 95f
private const val TOP_BAR_SPRING_STIFFNESS = 110f

@Composable
fun AutoHidingTransportOverlay(
    isVisible: Boolean,
    isPaused: Boolean,
    isBuiltInAmbientEnabled: Boolean = false,
    onIntent: (GuidedSessionPlayerIntent) -> Unit,
    adaptiveMetrics: PlayerAdaptiveMetrics = PlayerAdaptiveMetrics.CompactDefault,
    modifier: Modifier = Modifier,
) {
    val transition = updateTransition(
        targetState = isVisible,
        label = "PlayerTransportOverlaySpringPop",
    )
    val scrimAlphaState = transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(durationMillis = 360, easing = FastOutSlowInEasing)
            } else {
                tween(durationMillis = 220, easing = FastOutSlowInEasing)
            }
        },
        label = "ScrimAlpha",
    ) { visible -> if (visible) 1f else 0f }

    val shouldMountOverlay by remember {
        derivedStateOf { isVisible || scrimAlphaState.value > 0.005f }
    }
    if (!shouldMountOverlay) return

    val topBarAlphaState = transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(durationMillis = 320, delayMillis = 60, easing = FastOutSlowInEasing)
            } else {
                tween(durationMillis = 180, easing = FastOutSlowInEasing)
            }
        },
        label = "TopBarAlpha",
    ) { visible -> if (visible) 1f else 0f }

    val topBarProgressState = transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                spring(dampingRatio = 0.80f, stiffness = TOP_BAR_SPRING_STIFFNESS)
            } else {
                tween(durationMillis = 200, easing = FastOutSlowInEasing)
            }
        },
        label = "TopBarProgress",
    ) { visible -> if (visible) 1f else 0f }

    val heroAlphaState = transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(durationMillis = 320, easing = FastOutSlowInEasing)
            } else {
                tween(durationMillis = 200, easing = FastOutSlowInEasing)
            }
        },
        label = "HeroAlpha",
    ) { visible -> if (visible) 1f else 0f }

    val heroScaleState = transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                spring(dampingRatio = 0.68f, stiffness = SPRING_POP_STIFFNESS)
            } else {
                tween(durationMillis = 200, easing = FastOutSlowInEasing)
            }
        },
        label = "HeroScale",
    ) { visible -> if (visible) 1f else 0.78f }

    val sideAlphaState = transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                tween(durationMillis = 340, delayMillis = 80, easing = FastOutSlowInEasing)
            } else {
                tween(durationMillis = 170, easing = FastOutSlowInEasing)
            }
        },
        label = "SideButtonsAlpha",
    ) { visible -> if (visible) 1f else 0f }

    val sideProgressState = transition.animateFloat(
        transitionSpec = {
            if (targetState) {
                spring(dampingRatio = 0.72f, stiffness = SPRING_POP_STIFFNESS)
            } else {
                tween(durationMillis = 190, easing = FastOutSlowInEasing)
            }
        },
        label = "SideButtonsProgress",
    ) { visible -> if (visible) 1f else 0f }

    val palette = LocalAppPalette.current

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrimAlphaState.value }
                .playerOverlayVignette(palette),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            OverlayTopActionsBar(
                isInteractive = isVisible,
                isBuiltInAmbientEnabled = isBuiltInAmbientEnabled,
                alphaState = topBarAlphaState,
                progressState = topBarProgressState,
                adaptiveMetrics = adaptiveMetrics,
                onExit = { onIntent(GuidedSessionPlayerIntent.RequestExitSession) },
                onToggleAmbient = { onIntent(GuidedSessionPlayerIntent.ToggleBackgroundAmbient) },
                onOpenInfo = { onIntent(GuidedSessionPlayerIntent.OpenInfoSheet) },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(
                        horizontal = adaptiveMetrics.horizontalPadding,
                        vertical = adaptiveMetrics.headerTopPadding,
                    ),
            )

            CenterIconTransportCluster(
                isInteractive = isVisible,
                isPaused = isPaused,
                heroAlphaState = heroAlphaState,
                heroScaleState = heroScaleState,
                sideAlphaState = sideAlphaState,
                sideProgressState = sideProgressState,
                onPrevious = { onIntent(GuidedSessionPlayerIntent.PreviousExercise) },
                onTogglePause = { onIntent(GuidedSessionPlayerIntent.TogglePause) },
                onNext = { onIntent(GuidedSessionPlayerIntent.NextExercise) },
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Composable
private fun OverlayTopActionsBar(
    isInteractive: Boolean,
    isBuiltInAmbientEnabled: Boolean,
    alphaState: State<Float>,
    progressState: State<Float>,
    adaptiveMetrics: PlayerAdaptiveMetrics,
    onExit: () -> Unit,
    onToggleAmbient: () -> Unit,
    onOpenInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val exitDescription = stringResource(Res.string.player_exit_session_description)
    val infoLabel = stringResource(Res.string.player_info_action)
    val ambientLabel = stringResource(
        if (isBuiltInAmbientEnabled) {
            Res.string.player_ambient_short_on
        } else {
            Res.string.player_ambient_short_off
        },
    )
    val surfaceButtonContainer = palette.surface.copy(alpha = 0.92f)
    val ambientContainer = if (isBuiltInAmbientEnabled) {
        palette.primarySoft.copy(alpha = 0.96f)
    } else {
        surfaceButtonContainer
    }
    val ambientContentColor = if (isBuiltInAmbientEnabled) palette.primary else palette.textPrimary

    Row(
        modifier = modifier
            .height(adaptiveMetrics.headerRowHeight)
            .graphicsLayer {
                val progress = progressState.value
                alpha = alphaState.value
                translationY = -12.dp.toPx() * (1f - progress)
                val scale = 0.95f + 0.05f * progress
                scaleX = scale
                scaleY = scale
            },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onExit,
            enabled = isInteractive,
            shape = CircleShape,
            border = BorderStroke(1.dp, palette.border),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = surfaceButtonContainer,
                contentColor = palette.textPrimary,
                disabledContainerColor = surfaceButtonContainer,
                disabledContentColor = palette.textPrimary,
            ),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier
                .size(adaptiveMetrics.headerRowHeight)
                .semantics { contentDescription = exitDescription },
        ) {
            CloseVectorIcon(color = palette.textPrimary, modifier = Modifier.size(18.dp))
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onToggleAmbient,
                enabled = isInteractive,
                shape = CircleShape,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isBuiltInAmbientEnabled) palette.primary else palette.border,
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = ambientContainer,
                    contentColor = ambientContentColor,
                    disabledContainerColor = ambientContainer,
                    disabledContentColor = ambientContentColor,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(adaptiveMetrics.headerRowHeight),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AmbientSoundVectorIcon(
                        color = ambientContentColor,
                        isMuted = !isBuiltInAmbientEnabled,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = ambientLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = adaptiveMetrics.upNextButtonFontSize,
                        ),
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenInfo,
                enabled = isInteractive,
                shape = CircleShape,
                border = BorderStroke(1.dp, palette.border),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = surfaceButtonContainer,
                    contentColor = palette.textPrimary,
                    disabledContainerColor = surfaceButtonContainer,
                    disabledContentColor = palette.textPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(adaptiveMetrics.headerRowHeight),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InfoVectorIcon(
                        color = palette.textPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = infoLabel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = adaptiveMetrics.upNextButtonFontSize,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun CenterIconTransportCluster(
    isInteractive: Boolean,
    isPaused: Boolean,
    heroAlphaState: State<Float>,
    heroScaleState: State<Float>,
    sideAlphaState: State<Float>,
    sideProgressState: State<Float>,
    onPrevious: () -> Unit,
    onTogglePause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val previousDescription = stringResource(Res.string.player_previous_action)
    val nextDescription = stringResource(Res.string.player_next_action)
    val playPauseDescription = stringResource(
        if (isPaused) Res.string.player_resume_action else Res.string.player_pause_action,
    )

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(CenterTransportSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SecondaryCircularTransportButton(
            isInteractive = isInteractive,
            contentDescriptionText = previousDescription,
            onClick = onPrevious,
            modifier = Modifier.graphicsLayer {
                val progress = sideProgressState.value
                alpha = sideAlphaState.value
                translationX = 44.dp.toPx() * (1f - progress)
                val scale = 0.66f + 0.34f * progress
                scaleX = scale
                scaleY = scale
            },
        ) {
            SkipTransportVectorIcon(
                isNext = false,
                color = palette.textPrimary,
                modifier = Modifier.size(38.dp),
            )
        }

        HeroPlayPauseTransportButton(
            isInteractive = isInteractive,
            isPaused = isPaused,
            contentDescriptionText = playPauseDescription,
            onClick = onTogglePause,
            modifier = Modifier.graphicsLayer {
                val scale = heroScaleState.value
                alpha = heroAlphaState.value
                scaleX = scale
                scaleY = scale
            },
        )

        SecondaryCircularTransportButton(
            isInteractive = isInteractive,
            contentDescriptionText = nextDescription,
            onClick = onNext,
            modifier = Modifier.graphicsLayer {
                val progress = sideProgressState.value
                alpha = sideAlphaState.value
                translationX = -44.dp.toPx() * (1f - progress)
                val scale = 0.66f + 0.34f * progress
                scaleX = scale
                scaleY = scale
            },
        ) {
            SkipTransportVectorIcon(
                isNext = true,
                color = palette.textPrimary,
                modifier = Modifier.size(38.dp),
            )
        }
    }
}

@Composable
private fun SecondaryCircularTransportButton(
    isInteractive: Boolean,
    contentDescriptionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit,
) {
    val palette = LocalAppPalette.current
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(SecondaryTransportButtonSize)
            .clip(CircleShape)
            .background(palette.surface.copy(alpha = 0.92f))
            .border(1.dp, palette.border, CircleShape)
            .semantics {
                role = Role.Button
                contentDescription = contentDescriptionText
            }
            .clickable(
                enabled = isInteractive,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        iconContent()
    }
}

@Composable
private fun HeroPlayPauseTransportButton(
    isInteractive: Boolean,
    isPaused: Boolean,
    contentDescriptionText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalAppPalette.current
    val pauseIconProgressState = animateFloatAsState(
        targetValue = if (isPaused) 0f else 1f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
        label = "PlayPauseIconSwap",
    )

    Button(
        onClick = onClick,
        enabled = isInteractive,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
            disabledContainerColor = palette.primary,
            disabledContentColor = palette.onPrimary,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .size(HeroTransportButtonSize)
            .semantics { contentDescription = contentDescriptionText },
    ) {
        Box(
            modifier = Modifier.size(56.dp),
            contentAlignment = Alignment.Center,
        ) {
            PlayVectorIcon(
                color = palette.onPrimary,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val playVisibility = 1f - pauseIconProgressState.value
                        alpha = playVisibility
                        val scale = 0.64f + 0.36f * playVisibility
                        scaleX = scale
                        scaleY = scale
                        rotationZ = -18f * (1f - playVisibility)
                    },
            )
            PauseVectorIcon(
                color = palette.onPrimary,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val pauseVisibility = pauseIconProgressState.value
                        alpha = pauseVisibility
                        val scale = 0.64f + 0.36f * pauseVisibility
                        scaleX = scale
                        scaleY = scale
                        rotationZ = 18f * (1f - pauseVisibility)
                    },
            )
        }
    }
}

@Preview(widthDp = 874, heightDp = 402, showBackground = true)
@Composable
private fun AutoHidingTransportOverlayPreview() {
    AppTheme(darkTheme = true) {
        AutoHidingTransportOverlay(
            isVisible = true,
            isPaused = true,
            isBuiltInAmbientEnabled = true,
            onIntent = {},
        )
    }
}
