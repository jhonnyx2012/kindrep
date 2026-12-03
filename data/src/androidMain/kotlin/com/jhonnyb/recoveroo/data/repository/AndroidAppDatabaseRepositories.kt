package com.jhonnyb.recoveroo.data.repository

import android.content.Context
import com.jhonnyb.recoveroo.data.local.database.createAndroidAppDatabase
import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogJsonSource

fun createAndroidAppDatabaseRepositories(
    context: Context,
    jsonSource: ExerciseCatalogJsonSource,
): AppDatabaseRepositories = createAppDatabaseRepositories(
    database = createAndroidAppDatabase(context),
    jsonSource = jsonSource,
)
