import SwiftUI

/// Destino **100% nativo** (ADR 0007): o lugar de uma tela que um SDK entrega pronta.
/// Par do `DeviceDetailActivity.kt`. Exemplo: apagar junto com `feature/devices`.
struct DeviceDetailView: View {

    let deviceId: String
    let title: String
    let onOpenSettings: () -> Void
    let onBack: (() -> Void)?

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            if let onBack {
                HStack(spacing: 8) {
                    Button("Voltar", action: onBack)
                    Text(title)
                        .font(.title2)
                }
                .frame(height: 56)
            }

            Text("Tela nativa")
                .font(.headline)
            Text("Dispositivo \(deviceId)")
                .foregroundStyle(.secondary)
            Text("Desenhada em SwiftUI, empilhada no mesmo UINavigationController "
                 + "das telas Compose. O swipe-back é o do UIKit nos dois casos.")
                .font(.footnote)
                .foregroundStyle(.secondary)

            Button("Abrir ajustes (volta para o Compose)", action: onOpenSettings)
                .buttonStyle(.borderedProminent)

            Spacer()
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
    }
}
