package com.jhonnyb.recoveroo.data.repository

import com.jhonnyb.recoveroo.data.local.database.createIosAppDatabase
import com.jhonnyb.recoveroo.data.seed.ExerciseCatalogJsonSource

fun createIosAppDatabaseRepositories(
    jsonSource: ExerciseCatalogJsonSource,
): AppDatabaseRepositories = createAppDatabaseRepositories(
    database = createIosAppDatabase(),
    jsonSource = jsonSource,
)
