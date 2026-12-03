package com.jhonnyb.recoveroo

import androidx.compose.ui.window.ComposeUIViewController
import com.jhonnyb.recoveroo.dependencyinjection.initializeDependencyInjection
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initializeDependencyInjection()
    return ComposeUIViewController {
        AppRoot()
    }
}
