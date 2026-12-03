package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import platform.UIKit.UIApplication

@Composable
actual fun KeepScreenAwakeEffect(enabled: Boolean) {
    if (LocalInspectionMode.current) return

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, enabled) {
        UIApplication.sharedApplication.idleTimerDisabled = enabled
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    UIApplication.sharedApplication.idleTimerDisabled = enabled
                }

                Lifecycle.Event.ON_PAUSE -> {
                    UIApplication.sharedApplication.idleTimerDisabled = false
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            UIApplication.sharedApplication.idleTimerDisabled = false
        }
    }
}
