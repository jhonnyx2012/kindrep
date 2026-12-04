package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable

/**
 * Intercepts system/hardware back presses when [enabled] is true.
 */
@Composable
expect fun SystemBackHandlerEffect(
    enabled: Boolean,
    onBack: () -> Unit,
)
