package com.kmpfoundation

import androidx.compose.ui.window.ComposeUIViewController
import com.kmpfoundation.di.AppGraph
import com.kmpfoundation.nav.Route
import com.kmpfoundation.ui.RouteContent
import platform.UIKit.UIViewController

/**
 * Uma raiz Compose **por destino** (ADR 0007), cada uma com o próprio ViewModelStore.
 * PascalCase porque o Swift a chama como construtor. `onBack` é `null` na raiz.
 */
@Suppress("FunctionNaming", "ktlint:standard:function-naming")
fun RouteViewController(
    route: Route,
    graph: AppGraph,
    onNavigate: (Route) -> Unit,
    onBack: (() -> Unit)?,
): UIViewController = ComposeUIViewController {
    RouteContent(route = route, graph = graph, onNavigate = onNavigate, onBack = onBack)
}
