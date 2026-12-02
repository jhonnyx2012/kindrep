package com.jhonnyb.kindrep.domain.repository

import com.jhonnyb.kindrep.domain.model.BackgroundAudioMode
import com.jhonnyb.kindrep.domain.model.ThemePreference
import com.jhonnyb.kindrep.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun recordDisclaimerAcceptance()

    suspend fun updateDefaultBreakDurationSeconds(durationSeconds: Int)

    suspend fun updateThemePreference(themePreference: ThemePreference)

    suspend fun updateSelectedVoiceId(voiceId: String?)

    suspend fun updateBackgroundAudioMode(backgroundAudioMode: BackgroundAudioMode)
}
