package com.jhonnyb.kindrep.data.local.database

import androidx.room3.Room
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun createIosKindrepDatabase(): KindrepDatabase {
    val documentsDirectory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    val basePath = requireNotNull(documentsDirectory?.path) {
        "Unable to resolve iOS NSDocumentDirectory for Kindrep database."
    }
    return buildKindrepDatabase(
        Room.databaseBuilder<KindrepDatabase>(
            name = "$basePath/$KINDREP_DATABASE_FILE_NAME",
        ),
    )
}
