package com.jhonnyb.kindrep.data.preferences

import android.content.Context
import com.jhonnyb.kindrep.domain.repository.UserPreferencesRepository

fun createAndroidUserPreferencesRepository(
    context: Context,
): UserPreferencesRepository {
    val applicationContext = context.applicationContext
    val dataStore = createKindrepPreferencesDataStore(
        producePath = {
            applicationContext.filesDir.resolve(KINDREP_PREFERENCES_FILE_NAME).absolutePath
        },
    )
    return DataStoreUserPreferencesRepository(dataStore = dataStore)
}
