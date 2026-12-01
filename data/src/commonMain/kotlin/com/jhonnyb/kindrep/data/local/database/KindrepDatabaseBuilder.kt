package com.jhonnyb.kindrep.data.local.database

import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

internal const val KINDREP_DATABASE_FILE_NAME: String = "kindrep.db"

internal fun buildKindrepDatabase(
    builder: RoomDatabase.Builder<KindrepDatabase>,
): KindrepDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .fallbackToDestructiveMigration(dropAllTables = true)
    .build()
