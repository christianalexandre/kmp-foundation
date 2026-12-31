package com.kmpfoundation.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.kmpfoundation.core.ui.designsystem.theme.AppTheme
import com.kmpfoundation.feature.devices.ui.DeviceDetailDestination
import com.kmpfoundation.feature.devices.ui.DeviceListDestination
import com.kmpfoundation.feature.devices.ui.DeviceSettingsDestination
import com.kmpfoundation.nav.Route

/**
 * O app inteiro: uma composição e um `NavHost`, dono da pilha (ADR 0010). Aqui só se liga
 * rota a destino; `if` que escolhe entre rotas é função pura em `nav/`, com teste.
 */
@Composable
fun App(devicePreview: @Composable (deviceId: String, modifier: Modifier) -> Unit) {
    AppTheme {
        val nav = rememberNavController()

        NavHost(navController = nav, startDestination = Route.DeviceList) {
            composable<Route.DeviceList> {
                DeviceListDestination(
                    onDeviceSelected = { nav.navigate(Route.DeviceDetail(it)) },
                    onDeviceSettings = { nav.navigate(Route.DeviceSettings(it)) },
                )
            }
            composable<Route.DeviceDetail> { entry ->
                val route = entry.toRoute<Route.DeviceDetail>()
                DeviceDetailDestination(
                    deviceId = route.deviceId,
                    preview = devicePreview,
                    onSettings = { nav.navigate(Route.DeviceSettings(route.deviceId)) },
                    onBack = { nav.popBackStack() },
                )
            }
            composable<Route.DeviceSettings> { entry ->
                DeviceSettingsDestination(
                    deviceId = entry.toRoute<Route.DeviceSettings>().deviceId,
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}
