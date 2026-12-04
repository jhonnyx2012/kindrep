package com.jhonnyb.recoveroo

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.jhonnyb.recoveroo.domain.model.ThemePreference
import com.jhonnyb.recoveroo.navigation.AppDestination
import com.jhonnyb.recoveroo.navigation.AppNavigationHost
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellEffect
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellIntent
import com.jhonnyb.recoveroo.presentation.shell.ApplicationShellViewModel
import com.jhonnyb.recoveroo.ui.dialogs.SafetyNoticeDialog
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette
import com.jhonnyb.recoveroo.ui.theme.ProvideAdaptiveWindowLayout
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppRoot() {
    val shellViewModel: ApplicationShellViewModel = koinViewModel()
    val shellState by shellViewModel.state.collectAsStateWithLifecycle()
    val isDarkTheme = when (shellState.themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    AppTheme(darkTheme = isDarkTheme) {
        val navigationController = rememberNavController()
        val palette = LocalAppPalette.current

        ObserveShellEffects(
            shellViewModel = shellViewModel,
            navigationController = navigationController,
        )

        if (shellState.isSafetyDialogVisible) {
            SafetyNoticeDialog(
                onDismiss = {
                    shellViewModel.onIntent(ApplicationShellIntent.DismissSafetyDialog)
                },
            )
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.canvas,
        ) {
            ProvideAdaptiveWindowLayout {
                if (shellState.isPreferencesLoaded) {
                    AppNavigationHost(
                        navigationController = navigationController,
                        shellState = shellState,
                        onShellIntent = shellViewModel::onIntent,
                    )
                }
            }
        }
    }
}

@Composable
private fun ObserveShellEffects(
    shellViewModel: ApplicationShellViewModel,
    navigationController: NavHostController,
) {
    LaunchedEffect(shellViewModel, navigationController) {
        shellViewModel.effects.collect { effect ->
            when (effect) {
                ApplicationShellEffect.NavigateToTodayAfterOnboarding -> {
                    navigationController.navigate(AppDestination.Today) {
                        popUpTo(AppDestination.Welcome) { inclusive = true }
                    }
                }

                is ApplicationShellEffect.NavigateToTopLevelDestination -> {
                    val targetRoute = when (effect.destination) {
                        TopLevelDestination.TODAY -> AppDestination.Today
                        TopLevelDestination.ROUTINES -> AppDestination.Routines
                        TopLevelDestination.PROGRESS -> AppDestination.Progress
                    }
                    navigationController.navigate(targetRoute) {
                        launchSingleTop = true
                    }
                }

                is ApplicationShellEffect.NavigateToGuidedSession -> {
                    navigationController.navigate(
                        AppDestination.GuidedSessionPlayer(
                            routineIdentifier = effect.routineIdentifier,
                        ),
                    )
                }
            }
        }
    }
}
