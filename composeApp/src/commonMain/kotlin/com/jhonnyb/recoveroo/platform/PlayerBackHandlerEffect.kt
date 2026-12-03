package com.jhonnyb.recoveroo.platform

import androidx.compose.runtime.Composable

/**
 * Intercepts system/hardware back presses while the Guided Session Player is active so users
 * see the early-exit confirmation dialog instead of accidentally losing session progress.
 */
@Composable
expect fun PlayerBackHandlerEffect(
    enabled: Boolean,
    onBack: () -> Unit,
)
