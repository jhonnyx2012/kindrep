package com.jhonnyb.recoveroo.domain.repository

import com.jhonnyb.recoveroo.domain.model.BackgroundAudioMode
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun recordDisclaimerAcceptance()

    suspend fun updateDefaultBreakDurationSeconds(durationSeconds: Int)

    suspend fun updateThemePreference(themePreference: ThemePreference)

    suspend fun updateSelectedVoiceId(voiceId: String?)

    suspend fun updateBackgroundAudioMode(backgroundAudioMode: BackgroundAudioMode)
}
