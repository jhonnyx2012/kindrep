package com.jhonnyb.kindrep.dependencyinjection

import com.jhonnyb.kindrep.data.preferences.createIosUserPreferencesRepository
import com.jhonnyb.kindrep.data.repository.KindrepDatabaseRepositories
import com.jhonnyb.kindrep.data.repository.createIosKindrepDatabaseRepositories
import com.jhonnyb.kindrep.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.kindrep.domain.repository.RoutineRepository
import com.jhonnyb.kindrep.domain.repository.SessionLogRepository
import com.jhonnyb.kindrep.domain.repository.UserPreferencesRepository
import com.jhonnyb.kindrep.domain.service.AudioCueService
import com.jhonnyb.kindrep.domain.service.MediaAssetLocator
import com.jhonnyb.kindrep.platform.AppleAudioCueService
import com.jhonnyb.kindrep.platform.AppleMediaAssetLocator
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
    single<AudioCueService>(createdAtStart = true) { AppleAudioCueService() }
    single<MediaAssetLocator> { AppleMediaAssetLocator() }
    single<UserPreferencesRepository> {
        createIosUserPreferencesRepository()
    }
    single<KindrepDatabaseRepositories> {
        createIosKindrepDatabaseRepositories(jsonSource = get())
    }
    single<ExerciseCatalogRepository> { get<KindrepDatabaseRepositories>().exerciseCatalogRepository }
    single<RoutineRepository> { get<KindrepDatabaseRepositories>().routineRepository }
    single<SessionLogRepository> { get<KindrepDatabaseRepositories>().sessionLogRepository }
}
