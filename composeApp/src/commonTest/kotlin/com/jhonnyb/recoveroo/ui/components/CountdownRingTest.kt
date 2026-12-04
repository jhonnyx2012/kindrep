package com.jhonnyb.recoveroo.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CountdownRingTest {

    @Test
    fun sweepFractionDrainsMonotonicallyAcrossFinalThreeSecondBoundaryWithoutResetting() {
        val totalSeconds = 30f
        val justBeforeFinalWindow = countdownSweepFraction(3.01f, totalSeconds)
        val atFinalWindowBoundary = countdownSweepFraction(3.00f, totalSeconds)
        val insideFinalWindow = countdownSweepFraction(2.50f, totalSeconds)

        assertTrue(justBeforeFinalWindow > atFinalWindowBoundary)
        assertTrue(atFinalWindowBoundary > insideFinalWindow)
        assertEquals(0.10f, atFinalWindowBoundary, 0.0001f)
    }

    @Test
    fun sweepFractionReachesZeroByFinalBeepAndStaysInFinalWindow() {
        val totalSeconds = 8f
        assertEquals(1.0f, countdownSweepFraction(8.0f, totalSeconds), 0.0001f)
        assertEquals(0.125f, countdownSweepFraction(1.0f, totalSeconds), 0.0001f)
        assertEquals(0.0f, countdownSweepFraction(0.0f, totalSeconds), 0.0001f)

        assertTrue(isFinalCountdownWindow(0.0f, totalSeconds))
        assertEquals(1, countdownDisplayedSecond(0.0f, totalSeconds))
    }

    @Test
    fun displayedSecondAndFinalWindowTransitionCleanlyAtThreeSecondBoundary() {
        val totalSeconds = 10f
        assertFalse(isFinalCountdownWindow(3.01f, totalSeconds))
        assertEquals(4, countdownDisplayedSecond(3.01f, totalSeconds))

        assertTrue(isFinalCountdownWindow(3.00f, totalSeconds))
        assertEquals(3, countdownDisplayedSecond(3.00f, totalSeconds))
        assertEquals(3, countdownDisplayedSecond(2.01f, totalSeconds))
        assertEquals(2, countdownDisplayedSecond(2.00f, totalSeconds))
        assertEquals(1, countdownDisplayedSecond(0.05f, totalSeconds))
    }

    @Test
    fun outOfRangeAndZeroTotalInputsClampSafely() {
        assertEquals(0.0f, countdownSweepFraction(-2f, 8f), 0.0001f)
        assertEquals(1.0f, countdownSweepFraction(12f, 8f), 0.0001f)
        assertEquals(0.0f, countdownSweepFraction(0f, 0f), 0.0001f)
        assertEquals(1, countdownDisplayedSecond(-1f, 8f))
    }
}
