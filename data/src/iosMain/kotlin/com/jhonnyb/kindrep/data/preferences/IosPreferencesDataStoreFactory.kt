package com.jhonnyb.kindrep.data.preferences

import com.jhonnyb.kindrep.domain.repository.UserPreferencesRepository
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun createIosUserPreferencesRepository(): UserPreferencesRepository {
    val dataStore = createKindrepPreferencesDataStore(
        producePath = {
            val documentsDirectory = NSFileManager.defaultManager.URLForDirectory(
                directory = NSDocumentDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = false,
                error = null,
            )
            val basePath = requireNotNull(documentsDirectory?.path) {
                "Unable to resolve iOS NSDocumentDirectory for Kindrep preferences."
            }
            "$basePath/$KINDREP_PREFERENCES_FILE_NAME"
        },
    )
    return DataStoreUserPreferencesRepository(dataStore = dataStore)
}
