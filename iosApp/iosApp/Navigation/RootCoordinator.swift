import Shared
import SwiftUI
import UIKit

/// Dono da pilha no iOS (ADR 0007): apresenta a `Route` que recebe, nunca escolhe destino.
/// A nav bar fica escondida sempre; escondê-la só na raiz mostra a tela de saída na faixa
/// da barra durante o push (SDD 02).
final class RootCoordinator: NSObject {

    private let graph: AppGraph
    private weak var navigationController: UINavigationController?

    init(graph: AppGraph) {
        self.graph = graph
    }

    func makeNavigationController() -> UINavigationController {
        let root = controller(for: NavigationPolicy.shared.start, canGoBack: false)
        let nav = UINavigationController(rootViewController: root)
        nav.setNavigationBarHidden(true, animated: false)
        // Sem a barra, o UIKit desabilita o swipe-back. Assumir o delegate o traz de
        // volta — é o gesto do sistema, não uma imitação, que é o motivo do ADR 0007.
        nav.interactivePopGestureRecognizer?.delegate = self
        navigationController = nav
        return nav
    }

    // MARK: - Apresentação

    private func navigate(to route: Route) {
        let next = controller(for: route, canGoBack: true)
        navigationController?.pushViewController(next, animated: true)
    }

    private func pop() {
        navigationController?.popViewController(animated: true)
    }

    /// O Swift vê `RouteX`, e não `Route.X`: `sealed interface` vira protocolo Objective-C, que
    /// não aninha tipo. `canGoBack` é `false` só na raiz, e é o que tira o cabeçalho.
    private func controller(for route: Route, canGoBack: Bool) -> UIViewController {
        let onBack: (() -> Void)? = canGoBack ? { [weak self] in self?.pop() } : nil

        if let detail = route as? RouteDeviceDetail {
            // Destino nativo: SwiftUI puro, sem Compose. É onde uma tela de SDK
            // entraria no app real.
            return UIHostingController(
                rootView: DeviceDetailView(
                    deviceId: detail.deviceId,
                    title: RouteTitleKt.titleOf(route: route),
                    onOpenSettings: { [weak self] in
                        self?.navigate(to: NavigationPolicy.shared.onDeviceSettings(deviceId: detail.deviceId))
                    },
                    onBack: onBack
                )
            )
        }

        return RouteViewControllerKt.RouteViewController(
            route: route,
            graph: graph,
            onNavigate: { [weak self] next in
                self?.navigate(to: next)
            },
            onBack: onBack
        )
    }

}

extension RootCoordinator: UIGestureRecognizerDelegate {

    /// Sem isto o gesto dispararia também na raiz, onde não há para onde voltar —
    /// o UIKit trava a navegação quando isso acontece.
    func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        (navigationController?.viewControllers.count ?? 0) > 1
    }
}
