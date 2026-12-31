import SwiftUI

/// Superfície nativa de exemplo: aqui entra a view que um SDK entrega (player, mapa). Par do
/// `DevicePreviewView.kt`. Apagar junto com `feature/devices`.
struct DevicePreviewView: View {

    let deviceId: String

    var body: some View {
        Text("SwiftUI\n\(deviceId)")
            .multilineTextAlignment(.center)
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color(.darkGray))
    }
}
