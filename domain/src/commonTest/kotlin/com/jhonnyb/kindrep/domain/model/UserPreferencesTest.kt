package com.jhonnyb.kindrep.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class UserPreferencesTest {

    @Test
    fun defaultPreferencesUseUnacceptedDisclaimerFiveSecondBreakAndSystemTheme() {
        val preferences = UserPreferences()

        assertFalse(preferences.hasAcceptedDisclaimer)
        assertEquals(UserPreferences.BREAK_DURATION_SHORT_SECONDS, preferences.defaultBreakDurationSeconds)
        assertEquals(ThemePreference.SYSTEM, preferences.themePreference)
    }

    @Test
    fun normalizeBreakDurationSecondsSnapsToFiveAndTenSecondPresets() {
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(0))
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(5))
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(9))
        assertEquals(10, UserPreferences.normalizeBreakDurationSeconds(10))
        assertEquals(10, UserPreferences.normalizeBreakDurationSeconds(15))
    }
}
