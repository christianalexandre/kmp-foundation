package com.kmpfoundation.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.kmpfoundation.core.ui.designsystem.component.AppScreen
import com.kmpfoundation.core.ui.designsystem.theme.AppTheme
import com.kmpfoundation.di.AppGraph
import com.kmpfoundation.feature.devices.ui.DeviceListScreen
import com.kmpfoundation.feature.devices.ui.DeviceSettingsScreen
import com.kmpfoundation.nav.NavigationPolicy
import com.kmpfoundation.nav.Route
import com.kmpfoundation.nav.titleOf

/**
 * Liga **uma** rota à tela dela; nenhuma tela nasce aqui (ADR 0007).
 * [onBack] é `null` na raiz da pilha, e quem sabe disso é a casca.
 */
@Composable
fun RouteContent(
    route: Route,
    graph: AppGraph,
    onNavigate: (Route) -> Unit,
    onBack: (() -> Unit)?,
) {
    AppTheme {
        AppScreen(title = titleOf(route), onBack = onBack) {
            when (route) {
                is Route.Devices -> DeviceListScreen(
                    viewModel = viewModel { graph.devices.listViewModel() },
                    onDeviceSelected = { onNavigate(NavigationPolicy.onDeviceSelected(it)) },
                    onDeviceSettings = { onNavigate(NavigationPolicy.onDeviceSettings(it)) },
                )

                is Route.DeviceSettings -> DeviceSettingsScreen(
                    viewModel = viewModel { graph.devices.settingsViewModel(route.deviceId) },
                )

                // Desenhada pela plataforma: a casca nunca chama RouteContent com ela.
                is Route.DeviceDetail -> Unit
            }
        }
    }
}
