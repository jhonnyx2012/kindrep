package com.jhonnyb.kindrep.data.repository

import com.jhonnyb.kindrep.data.local.database.createIosKindrepDatabase
import com.jhonnyb.kindrep.data.seed.ExerciseCatalogJsonSource

fun createIosKindrepDatabaseRepositories(
    jsonSource: ExerciseCatalogJsonSource,
): KindrepDatabaseRepositories = createKindrepDatabaseRepositories(
    database = createIosKindrepDatabase(),
    jsonSource = jsonSource,
)
