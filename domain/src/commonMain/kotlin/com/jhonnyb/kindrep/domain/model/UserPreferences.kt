package com.jhonnyb.kindrep.domain.model

enum class ThemePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val hasAcceptedDisclaimer: Boolean = false,
    val defaultBreakDurationSeconds: Int = BREAK_DURATION_SHORT_SECONDS,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
) {
    companion object {
        const val BREAK_DURATION_SHORT_SECONDS: Int = 5
        const val BREAK_DURATION_LONG_SECONDS: Int = 10

        fun normalizeBreakDurationSeconds(durationSeconds: Int): Int =
            if (durationSeconds >= BREAK_DURATION_LONG_SECONDS) {
                BREAK_DURATION_LONG_SECONDS
            } else {
                BREAK_DURATION_SHORT_SECONDS
            }
    }
}
