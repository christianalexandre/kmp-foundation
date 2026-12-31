import Shared
import SwiftUI

@main
struct iOSApp: App {

    /// Dono do grafo no iOS: uma vez por processo, e nunca numa `View` (ADR 0003). O `do` no
    /// nome é do Kotlin/Native, que evita o prefixo `init` do Objective-C.
    init() {
        AppKoinKt.doInitKoin(deviceScanner: SwiftDeviceScanner())
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
