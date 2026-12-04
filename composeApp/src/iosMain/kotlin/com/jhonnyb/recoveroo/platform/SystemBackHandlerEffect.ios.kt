package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable

@Composable
actual fun SystemBackHandlerEffect(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    // iOS has no hardware back button; edge-swipe navigation is managed by UIKit.
}
