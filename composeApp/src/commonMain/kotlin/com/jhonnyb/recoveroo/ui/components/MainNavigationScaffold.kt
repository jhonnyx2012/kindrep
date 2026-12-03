package com.jhonnyb.recoveroo.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.jhonnyb.recoveroo.navigation.TopLevelDestination
import com.jhonnyb.recoveroo.ui.theme.AppTheme
import com.jhonnyb.recoveroo.ui.theme.LocalAppPalette

@Composable
fun MainNavigationScaffold(
    selectedDestination: TopLevelDestination,
    onSelectDestination: (TopLevelDestination) -> Unit,
    content: @Composable () -> Unit,
) {
    val palette = LocalAppPalette.current

    Scaffold(
        containerColor = palette.canvas,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            AppBottomNavigationBar(
                selectedDestination = selectedDestination,
                onSelectDestination = onSelectDestination,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            content()
        }
    }
}

@Preview
@Composable
private fun MainNavigationScaffoldPreview() {
    AppTheme {
        MainNavigationScaffold(
            selectedDestination = TopLevelDestination.TODAY,
            onSelectDestination = {},
            content = {},
        )
    }
}
