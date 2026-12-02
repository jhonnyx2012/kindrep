package com.jhonnyb.kindrep.dependencyinjection

import com.jhonnyb.kindrep.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.kindrep.domain.repository.ExerciseCatalogRepository
import com.jhonnyb.kindrep.domain.repository.RoutineRepository
import com.jhonnyb.kindrep.domain.repository.SessionLogRepository
import com.jhonnyb.kindrep.domain.repository.UserPreferencesRepository
import com.jhonnyb.kindrep.domain.service.AudioCueService
import com.jhonnyb.kindrep.domain.service.MediaAssetLocator
import com.jhonnyb.kindrep.domain.service.SessionAudioCueScriptResolver
import com.jhonnyb.kindrep.fakes.FakeAudioCueService
import com.jhonnyb.kindrep.fakes.FakeExerciseCatalogRepository
import com.jhonnyb.kindrep.fakes.FakeMediaAssetLocator
import com.jhonnyb.kindrep.fakes.FakeRoutineRepository
import com.jhonnyb.kindrep.fakes.FakeSessionLogRepository
import com.jhonnyb.kindrep.fakes.FakeUserPreferencesRepository
import com.jhonnyb.kindrep.presentation.editor.RoutineEditorViewModel
import com.jhonnyb.kindrep.presentation.picker.ExerciseLibraryPickerViewModel
import com.jhonnyb.kindrep.presentation.player.GuidedSessionPlayerViewModel
import com.jhonnyb.kindrep.presentation.routines.RoutinesViewModel
import com.jhonnyb.kindrep.presentation.shell.ApplicationShellViewModel
import com.jhonnyb.kindrep.presentation.today.TodayViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class DependencyInjectionGraphTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun applicationModuleResolvesDomainContractsAndPresentationViewModels() {
        val testDataModule = module {
            single<AudioCueService> { FakeAudioCueService() }
            single<MediaAssetLocator> { FakeMediaAssetLocator() }
            single<UserPreferencesRepository> { FakeUserPreferencesRepository() }
            single<ExerciseCatalogRepository> { FakeExerciseCatalogRepository() }
            single<RoutineRepository> { FakeRoutineRepository() }
            single<SessionLogRepository> { FakeSessionLogRepository() }
        }
        val koin = startKoin {
            modules(testDataModule, applicationModule)
        }.koin

        assertNotNull(koin.get<ExerciseCatalogJsonSource>())
        assertNotNull(koin.get<UserPreferencesRepository>())
        assertNotNull(koin.get<ExerciseCatalogRepository>())
        assertNotNull(koin.get<RoutineRepository>())
        assertNotNull(koin.get<SessionLogRepository>())
        assertNotNull(koin.get<AudioCueService>())
        assertNotNull(koin.get<SessionAudioCueScriptResolver>())
        assertNotNull(koin.get<MediaAssetLocator>())
        assertNotNull(koin.get<ApplicationShellViewModel>())
        assertNotNull(koin.get<TodayViewModel>())
        assertNotNull(koin.get<RoutinesViewModel>())
        assertNotNull(
            koin.get<RoutineEditorViewModel> {
                parametersOf(null)
            },
        )
        assertNotNull(
            koin.get<ExerciseLibraryPickerViewModel> {
                parametersOf(listOf("ex-cat-cow"))
            },
        )
        assertNotNull(
            koin.get<GuidedSessionPlayerViewModel> {
                parametersOf("routine-1")
            },
        )
    }
}
