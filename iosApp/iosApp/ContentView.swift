import UIKit
import SwiftUI
import ComposeApp

private final class ImmersiveModeObserver: ObservableObject {
    @Published var isStatusBarHidden: Bool = false

    init() {
        IosImmersiveModeController.shared.setOnStateChangedListener { [weak self] hidden in
            DispatchQueue.main.async {
                withAnimation(.easeInOut(duration: 0.2)) {
                    self?.isStatusBarHidden = hidden.boolValue
                }
            }
        }
    }

    deinit {
        IosImmersiveModeController.shared.setOnStateChangedListener(listener: nil)
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    @StateObject private var immersiveMode = ImmersiveModeObserver()

    var body: some View {
        ComposeView()
            .ignoresSafeArea(.all)
            .statusBarHidden(immersiveMode.isStatusBarHidden)
            .persistentSystemOverlays(immersiveMode.isStatusBarHidden ? .hidden : .automatic)
    }
}
