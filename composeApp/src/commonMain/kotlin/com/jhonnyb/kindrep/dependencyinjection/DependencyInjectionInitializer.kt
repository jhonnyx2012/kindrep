package com.jhonnyb.kindrep.dependencyinjection

import com.jhonnyb.kindrep.data.seed.ExerciseCatalogJsonSource
import com.jhonnyb.kindrep.domain.service.SessionAudioCueScriptResolver
import com.jhonnyb.kindrep.platform.ComposeResourceAudioCueScriptResolver
import com.jhonnyb.kindrep.platform.ComposeResourceExerciseCatalogJsonSource
import com.jhonnyb.kindrep.presentation.editor.RoutineEditorViewModel
import com.jhonnyb.kindrep.presentation.picker.ExerciseLibraryPickerViewModel
import com.jhonnyb.kindrep.presentation.player.GuidedSessionPlayerViewModel
import com.jhonnyb.kindrep.presentation.routines.RoutinesViewModel
import com.jhonnyb.kindrep.presentation.shell.ApplicationShellViewModel
import com.jhonnyb.kindrep.presentation.today.TodayViewModel
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val applicationModule = module {
    single<ExerciseCatalogJsonSource> { ComposeResourceExerciseCatalogJsonSource() }
    single<SessionAudioCueScriptResolver> { ComposeResourceAudioCueScriptResolver() }
    viewModel { ApplicationShellViewModel(get(), get()) }
    viewModel { TodayViewModel(routineRepository = get(), sessionLogRepository = get()) }
    viewModel { RoutinesViewModel(routineRepository = get()) }
    viewModel { parameters ->
        RoutineEditorViewModel(
            routineRepository = get(),
            exerciseCatalogRepository = get(),
            routineId = parameters.getOrNull<String>(),
        )
    }
    viewModel { parameters ->
        ExerciseLibraryPickerViewModel(
            exerciseCatalogRepository = get(),
            initialSelectedExerciseIds = parameters.getOrNull<List<String>>().orEmpty(),
        )
    }
    viewModel { parameters ->
        GuidedSessionPlayerViewModel(
            routineRepository = get(),
            sessionLogRepository = get(),
            userPreferencesRepository = get(),
            audioCueService = get(),
            audioCueScriptResolver = get(),
            mediaAssetLocator = get(),
            routineIdentifier = parameters.getOrNull<String>(),
        )
    }
}

private var activeKoinApplication: KoinApplication? = null

fun initializeDependencyInjection(
    applicationConfiguration: KoinAppDeclaration = {},
): KoinApplication {
    activeKoinApplication?.let { return it }
    val createdApplication = startKoin {
        applicationConfiguration()
        modules(platformDataModule(), applicationModule)
    }
    activeKoinApplication = createdApplication
    return createdApplication
}
