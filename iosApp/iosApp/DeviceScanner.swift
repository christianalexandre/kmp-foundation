import Foundation
import Shared

/// Simula uma busca, um dispositivo por intervalo; o SDK real entra aqui. O `Timer` segue
/// disparando até alguém invalidá-lo, e o RunLoop principal entrega os callbacks em série.
final class SwiftDeviceScanner: NSObject, DeviceScanner {
    private static let intervalSeconds = 0.8
    private static let maxDevices = 5

    var isAvailable: Bool { true }

    func startScan(callback: DeviceScanCallback) -> Cancellable {
        var found = 0

        let timer = Timer.scheduledTimer(
            withTimeInterval: Self.intervalSeconds,
            repeats: true
        ) { timer in
            found += 1
            callback.onDeviceFound(id: "ios-\(found)", name: "Câmera \(found)")
            if found >= Self.maxDevices {
                timer.invalidate()
                callback.onFinished(errorMessage: nil)
            }
        }

        return CallHandle(onCancel: { timer.invalidate() })
    }
}
