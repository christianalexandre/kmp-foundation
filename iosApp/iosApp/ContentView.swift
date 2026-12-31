import Shared
import SwiftUI
import UIKit

/// O Compose inteiro num view controller só (ADR 0010).
struct ComposeView: UIViewControllerRepresentable {

    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(devicePreview: { deviceId in
            UIHostingController(rootView: DevicePreviewView(deviceId: deviceId))
        })
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        // De borda a borda: quem cede espaço às barras do sistema é o `AppScreen`.
        ComposeView()
            .ignoresSafeArea()
    }
}
