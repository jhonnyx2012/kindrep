package com.jhonnyb.kindrep.data.local.database

import android.content.Context
import androidx.room3.Room

fun createAndroidKindrepDatabase(context: Context): KindrepDatabase {
    val applicationContext = context.applicationContext
    val databaseFile = applicationContext.getDatabasePath(KINDREP_DATABASE_FILE_NAME)
    return buildKindrepDatabase(
        Room.databaseBuilder<KindrepDatabase>(
            context = applicationContext,
            name = databaseFile.absolutePath,
        ),
    )
}
