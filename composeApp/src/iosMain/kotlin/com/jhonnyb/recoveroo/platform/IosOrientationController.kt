package com.jhonnyb.recoveroo.platform

import platform.UIKit.UIApplication
import platform.UIKit.UIInterfaceOrientationMask
import platform.UIKit.UIInterfaceOrientationMaskAllButUpsideDown
import platform.UIKit.UIInterfaceOrientationMaskLandscape
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene
import platform.UIKit.UIWindowSceneGeometryPreferencesIOS
import platform.UIKit.setNeedsUpdateOfSupportedInterfaceOrientations

object IosOrientationController {
    var supportedInterfaceOrientations: UIInterfaceOrientationMask =
        UIInterfaceOrientationMaskAllButUpsideDown
        private set

    fun requestLandscape() {
        supportedInterfaceOrientations = UIInterfaceOrientationMaskLandscape
        applyOrientationPreference(UIInterfaceOrientationMaskLandscape)
    }

    fun restoreNaturalOrientation() {
        supportedInterfaceOrientations = UIInterfaceOrientationMaskAllButUpsideDown
        applyOrientationPreference(UIInterfaceOrientationMaskAllButUpsideDown)
    }

    private fun applyOrientationPreference(mask: UIInterfaceOrientationMask) {
        val scenes = UIApplication.sharedApplication.connectedScenes
        for (scene in scenes) {
            val windowScene = scene as? UIWindowScene ?: continue
            for (windowObject in windowScene.windows) {
                val window = windowObject as? UIWindow ?: continue
                window.rootViewController?.setNeedsUpdateOfSupportedInterfaceOrientations()
            }
            val preferences = UIWindowSceneGeometryPreferencesIOS(interfaceOrientations = mask)
            windowScene.requestGeometryUpdateWithPreferences(
                geometryPreferences = preferences,
                errorHandler = null,
            )
        }
    }
}
