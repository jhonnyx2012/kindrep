package com.jhonnyb.recoveroo.platform

/**
 * Coordinates fullscreen immersive chrome (status bar and persistent system overlays)
 * between Compose Multiplatform screens and the SwiftUI host on iOS / iPadOS.
 */
object IosImmersiveModeController {
    var isStatusBarHidden: Boolean = false
        private set

    private var onStateChangedListener: ((Boolean) -> Unit)? = null

    fun setOnStateChangedListener(listener: ((Boolean) -> Unit)?) {
        onStateChangedListener = listener
        listener?.invoke(isStatusBarHidden)
    }

    fun enterImmersivePlayer() {
        if (isStatusBarHidden) return
        isStatusBarHidden = true
        onStateChangedListener?.invoke(true)
    }

    fun exitImmersivePlayer() {
        if (!isStatusBarHidden) return
        isStatusBarHidden = false
        onStateChangedListener?.invoke(false)
    }
}
