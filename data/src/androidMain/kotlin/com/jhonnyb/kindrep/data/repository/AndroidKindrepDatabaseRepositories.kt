package com.jhonnyb.kindrep.data.repository

import android.content.Context
import com.jhonnyb.kindrep.data.local.database.createAndroidKindrepDatabase
import com.jhonnyb.kindrep.data.seed.ExerciseCatalogJsonSource

fun createAndroidKindrepDatabaseRepositories(
    context: Context,
    jsonSource: ExerciseCatalogJsonSource,
): KindrepDatabaseRepositories = createKindrepDatabaseRepositories(
    database = createAndroidKindrepDatabase(context),
    jsonSource = jsonSource,
)
