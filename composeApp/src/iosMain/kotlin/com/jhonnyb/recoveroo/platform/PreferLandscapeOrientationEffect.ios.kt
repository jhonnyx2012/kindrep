package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalInspectionMode

@Composable
actual fun PreferLandscapeOrientationEffect() {
    if (LocalInspectionMode.current) return

    DisposableEffect(Unit) {
        IosOrientationController.requestLandscape()
        IosImmersiveModeController.enterImmersivePlayer()
        onDispose {
            IosImmersiveModeController.exitImmersivePlayer()
            IosOrientationController.restoreNaturalOrientation()
        }
    }
}
