package com.jhonnyb.recoveroo.ui.components

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlayerAdaptiveMetricsTest {

    @Test
    fun phoneLandscapeKeepsFullFigureScaleAndClearsHeaderAndCountdownRing() {
        val metrics = PlayerAdaptiveMetrics.compute(
            viewportWidth = 874.dp,
            viewportHeight = 402.dp,
        )

        assertEquals(1f, metrics.activeFigureScale, 0.01f)
        assertTrue(
            metrics.activeStageTopPadding >= metrics.headerTopPadding + metrics.headerRowHeight,
            "Stage top padding (${metrics.activeStageTopPadding}) must clear the top header.",
        )
        assertTrue(
            metrics.activeStageHorizontalPadding >= metrics.horizontalPadding + metrics.countdownRingSize,
            "Stage horizontal padding (${metrics.activeStageHorizontalPadding}) must clear the countdown ring.",
        )
        assertTrue(
            metrics.activeStageBottomPadding > metrics.bottomHudPadding + 80.dp,
            "Stage bottom padding (${metrics.activeStageBottomPadding}) must clear bottom phase cue and rep counter.",
        )
        assertTrue(
            14.dp + metrics.infoPausedBadgeTopPadding > metrics.progressTopPadding + metrics.progressBarHeight,
            "Timer Auto-Paused badge (14dp outer + ${metrics.infoPausedBadgeTopPadding}) must clear the top progress bar.",
        )
    }

    @Test
    fun tabletLandscapeScalesTypographyUpAndGentlyTapersFigureForDistanceLegibility() {
        val phone = PlayerAdaptiveMetrics.compute(viewportWidth = 874.dp, viewportHeight = 402.dp)
        val tablet = PlayerAdaptiveMetrics.compute(viewportWidth = 1180.dp, viewportHeight = 820.dp)

        assertTrue(tablet.titleFontSize.value > phone.titleFontSize.value + 10f)
        assertTrue(tablet.steadyFormCueFontSize.value > phone.steadyFormCueFontSize.value + 6f)
        assertTrue(tablet.upNextSetupFontSize.value > phone.upNextSetupFontSize.value + 5f)
        assertTrue(tablet.infoCardBodyFontSize.value > phone.infoCardBodyFontSize.value + 5f)
        assertTrue(tablet.infoSheetMaxWidth > phone.infoSheetMaxWidth)
        assertTrue(tablet.activeFigureScale < phone.activeFigureScale)
        assertTrue(tablet.activeFigureScale >= 0.90f)

        assertTrue(
            tablet.activeStageTopPadding >= tablet.headerTopPadding + tablet.headerRowHeight,
            "Tablet stage top padding must clear header.",
        )
        assertTrue(
            tablet.activeStageHorizontalPadding >= tablet.horizontalPadding + tablet.countdownRingSize,
            "Tablet stage horizontal padding must clear countdown ring.",
        )
    }

    @Test
    fun shortViewportPreservesUsableAnimationStageHeight() {
        val shortViewportHeight = 320.dp
        val metrics = PlayerAdaptiveMetrics.compute(
            viewportWidth = 640.dp,
            viewportHeight = shortViewportHeight,
        )
        val remainingStageHeight = shortViewportHeight - metrics.activeStageTopPadding - metrics.activeStageBottomPadding

        assertTrue(
            remainingStageHeight >= 150.dp,
            "Short landscape viewports should keep at least 150dp for the exercise stage, got $remainingStageHeight.",
        )
    }
}
