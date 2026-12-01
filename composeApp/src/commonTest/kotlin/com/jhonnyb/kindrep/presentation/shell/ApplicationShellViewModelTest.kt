package com.jhonnyb.kindrep.presentation.shell

import com.jhonnyb.kindrep.domain.model.ThemePreference
import com.jhonnyb.kindrep.domain.model.UserPreferences
import com.jhonnyb.kindrep.domain.service.AudioCueKeys
import com.jhonnyb.kindrep.fakes.FakeAudioCueService
import com.jhonnyb.kindrep.fakes.FakeExerciseCatalogRepository
import com.jhonnyb.kindrep.fakes.FakeUserPreferencesRepository
import com.jhonnyb.kindrep.navigation.TopLevelDestination
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ApplicationShellViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun firstLaunchLoadsUnacceptedDisclaimerSystemThemeAndSeedsCatalog() {
        val exerciseCatalogRepository = FakeExerciseCatalogRepository()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = exerciseCatalogRepository,
            audioCueService = FakeAudioCueService(),
        )

        assertEquals(1, exerciseCatalogRepository.seedInvocationCount)
        assertTrue(viewModel.state.value.isPreferencesLoaded)
        assertFalse(viewModel.state.value.hasAcceptedDisclaimer)
        assertEquals(ThemePreference.SYSTEM, viewModel.state.value.themePreference)
        assertEquals(TopLevelDestination.TODAY, viewModel.state.value.selectedDestination)
        assertFalse(viewModel.state.value.isSafetyDialogVisible)
    }

    @Test
    fun returningUserWithAcceptedDisclaimerAndDarkThemeHydratesImmediately() {
        val preferencesRepository = FakeUserPreferencesRepository(
            initialPreferences = UserPreferences(
                hasAcceptedDisclaimer = true,
                themePreference = ThemePreference.DARK,
            ),
        )

        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = preferencesRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
            audioCueService = FakeAudioCueService(),
        )

        assertTrue(viewModel.state.value.isPreferencesLoaded)
        assertTrue(viewModel.state.value.hasAcceptedDisclaimer)
        assertEquals(ThemePreference.DARK, viewModel.state.value.themePreference)
    }

    @Test
    fun themePreferenceUpdatesPropagateReactivelyToShellState() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = preferencesRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
            audioCueService = FakeAudioCueService(),
        )

        preferencesRepository.updateThemePreference(ThemePreference.LIGHT)

        assertEquals(ThemePreference.LIGHT, viewModel.state.value.themePreference)
    }

    @Test
    fun acceptingDisclaimerPersistsChoiceAndEmitsOnboardingNavigationEffect() = runTest {
        val preferencesRepository = FakeUserPreferencesRepository()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = preferencesRepository,
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
            audioCueService = FakeAudioCueService(),
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ApplicationShellIntent.AcceptDisclaimer)

        assertTrue(preferencesRepository.currentPreferences.hasAcceptedDisclaimer)
        assertTrue(viewModel.state.value.hasAcceptedDisclaimer)
        assertEquals(
            listOf<ApplicationShellEffect>(ApplicationShellEffect.NavigateToTodayAfterOnboarding),
            emittedEffects,
        )
    }

    @Test
    fun reselectingCurrentDestinationSuppressesDuplicateNavigationEffect() = runTest {
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
            audioCueService = FakeAudioCueService(),
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(
            ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.TODAY),
        )
        assertTrue(emittedEffects.isEmpty())

        viewModel.onIntent(
            ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.ROUTINES),
        )
        viewModel.onIntent(
            ApplicationShellIntent.SelectTopLevelDestination(TopLevelDestination.ROUTINES),
        )

        assertEquals(TopLevelDestination.ROUTINES, viewModel.state.value.selectedDestination)
        assertEquals(
            listOf<ApplicationShellEffect>(
                ApplicationShellEffect.NavigateToTopLevelDestination(TopLevelDestination.ROUTINES),
            ),
            emittedEffects,
        )
    }

    @Test
    fun openingAndDismissingSafetyDialogUpdatesVisibilityWithoutEmittingNavigation() = runTest {
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
            audioCueService = FakeAudioCueService(),
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ApplicationShellIntent.OpenSafetyDialog)
        assertTrue(viewModel.state.value.isSafetyDialogVisible)

        viewModel.onIntent(ApplicationShellIntent.DismissSafetyDialog)
        assertFalse(viewModel.state.value.isSafetyDialogVisible)
        assertTrue(emittedEffects.isEmpty())
    }

    @Test
    fun startingSessionPlaysReadyCueAndEmitsGuidedPlayerNavigationForRoutine() = runTest {
        val audioCueService = FakeAudioCueService()
        val viewModel = ApplicationShellViewModel(
            userPreferencesRepository = FakeUserPreferencesRepository(),
            exerciseCatalogRepository = FakeExerciseCatalogRepository(),
            audioCueService = audioCueService,
        )
        val emittedEffects = mutableListOf<ApplicationShellEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.collect { emittedEffects += it }
        }

        viewModel.onIntent(ApplicationShellIntent.StartSession("shoulder-mobility"))

        assertEquals(listOf(AudioCueKeys.READY), audioCueService.playedCueKeys)
        assertEquals(
            listOf<ApplicationShellEffect>(
                ApplicationShellEffect.NavigateToGuidedSession("shoulder-mobility"),
            ),
            emittedEffects,
        )
    }
}
