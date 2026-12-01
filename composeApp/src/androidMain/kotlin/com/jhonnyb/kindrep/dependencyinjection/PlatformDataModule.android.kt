package com.jhonnyb.kindrep.dependencyinjection

import com.jhonnyb.kindrep.data.preferences.createAndroidUserPreferencesRepository
import com.jhonnyb.kindrep.data.repository.KindrepDatabaseRepositories
import com.jhonnyb.kindrep.data.repository.createAndroidKindrepDatabaseRepositories
import com.jhonnyb.kindrep.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.kindrep.domain.repository.RoutineRepository
import com.jhonnyb.kindrep.domain.repository.SessionLogRepository
import com.jhonnyb.kindrep.domain.repository.UserPreferencesRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
    single<UserPreferencesRepository> {
        createAndroidUserPreferencesRepository(context = androidContext())
    }
    single<KindrepDatabaseRepositories> {
        createAndroidKindrepDatabaseRepositories(
            context = androidContext(),
            jsonSource = get(),
        )
    }
    single<ExerciseCatalogRepository> { get<KindrepDatabaseRepositories>().exerciseCatalogRepository }
    single<RoutineRepository> { get<KindrepDatabaseRepositories>().routineRepository }
    single<SessionLogRepository> { get<KindrepDatabaseRepositories>().sessionLogRepository }
}
