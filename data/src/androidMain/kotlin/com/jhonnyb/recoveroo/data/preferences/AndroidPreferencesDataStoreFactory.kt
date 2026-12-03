package com.jhonnyb.recoveroo.data.preferences

import android.content.Context
import com.jhonnyb.recoveroo.domain.repository.UserPreferencesRepository

fun createAndroidUserPreferencesRepository(
    context: Context,
): UserPreferencesRepository {
    val applicationContext = context.applicationContext
    val dataStore = createAppPreferencesDataStore(
        producePath = {
            applicationContext.filesDir.resolve(APP_PREFERENCES_FILE_NAME).absolutePath
        },
    )
    return DataStoreUserPreferencesRepository(dataStore = dataStore)
}
