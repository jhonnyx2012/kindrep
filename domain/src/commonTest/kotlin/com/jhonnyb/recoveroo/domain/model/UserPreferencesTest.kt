package com.jhonnyb.recoveroo.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserPreferencesTest {

    @Test
    fun defaultPreferencesUseExpectedAudioAndThemeDefaults() {
        val preferences = UserPreferences()

        assertFalse(preferences.hasAcceptedDisclaimer)
        assertEquals(UserPreferences.BREAK_DURATION_SHORT_SECONDS, preferences.defaultBreakDurationSeconds)
        assertEquals(ThemePreference.SYSTEM, preferences.themePreference)
        assertNull(preferences.selectedVoiceId)
        assertEquals(BackgroundAudioMode.EXTERNAL_OR_SILENCE, preferences.backgroundAudioMode)
        assertFalse(preferences.isBuiltInAmbientEnabled)
    }

    @Test
    fun normalizeBreakDurationSecondsSnapsToFiveAndTenSecondPresets() {
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(0))
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(5))
        assertEquals(5, UserPreferences.normalizeBreakDurationSeconds(9))
        assertEquals(10, UserPreferences.normalizeBreakDurationSeconds(10))
        assertEquals(10, UserPreferences.normalizeBreakDurationSeconds(15))
    }

    @Test
    fun normalizeVoiceIdTrimsAndTreatsBlankAsSystemDefault() {
        assertNull(UserPreferences.normalizeVoiceId(null))
        assertNull(UserPreferences.normalizeVoiceId(""))
        assertNull(UserPreferences.normalizeVoiceId("   "))
        assertEquals("en-us-x-sfg-local", UserPreferences.normalizeVoiceId("  en-us-x-sfg-local  "))
    }

    @Test
    fun isBuiltInAmbientEnabledReflectsBackgroundAudioMode() {
        val ambientPreferences = UserPreferences(
            backgroundAudioMode = BackgroundAudioMode.BUILT_IN_CALM_AMBIENT,
        )

        assertTrue(ambientPreferences.isBuiltInAmbientEnabled)
    }
}
