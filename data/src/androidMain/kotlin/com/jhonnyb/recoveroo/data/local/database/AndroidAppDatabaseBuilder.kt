package com.jhonnyb.recoveroo.data.local.database

import android.content.Context
import androidx.room3.Room

fun createAndroidAppDatabase(context: Context): AppDatabase {
    val applicationContext = context.applicationContext
    val databaseFile = applicationContext.getDatabasePath(APP_DATABASE_FILE_NAME)
    return buildAppDatabase(
        Room.databaseBuilder<AppDatabase>(
            context = applicationContext,
            name = databaseFile.absolutePath,
        ),
    )
}
