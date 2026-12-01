import SwiftUI
import UIKit
import ComposeApp

final class KindrepAppDelegate: NSObject, UIApplicationDelegate {
    func application(
        _ application: UIApplication,
        supportedInterfaceOrientationsFor window: UIWindow?
    ) -> UIInterfaceOrientationMask {
        UIInterfaceOrientationMask(
            rawValue: UInt(IosOrientationController.shared.supportedInterfaceOrientations)
        )
    }
}

@main
struct iOSApp: App {
    @UIApplicationDelegateAdaptor(KindrepAppDelegate.self)
    private var appDelegate

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
