package com.kmpfoundation.feature.devices.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kmpfoundation.core.ui.designsystem.component.AppScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/** O que o `:shared` enxerga da feature: moldura, título e ViewModel já resolvidos. */
@Composable
fun DeviceListDestination(
    onDeviceSelected: (String) -> Unit,
    onDeviceSettings: (String) -> Unit,
) {
    AppScreen(title = "Dispositivos", onBack = null) {
        DeviceListScreen(
            viewModel = koinViewModel(),
            onDeviceSelected = onDeviceSelected,
            onDeviceSettings = onDeviceSettings,
        )
    }
}

@Composable
fun DeviceDetailDestination(
    deviceId: String,
    preview: @Composable (deviceId: String, modifier: Modifier) -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit,
) {
    AppScreen(title = "Detalhe", onBack = onBack) {
        DeviceDetailScreen(deviceId = deviceId, preview = preview, onSettings = onSettings)
    }
}

@Composable
fun DeviceSettingsDestination(deviceId: String, onBack: () -> Unit) {
    AppScreen(title = "Ajustes", onBack = onBack) {
        DeviceSettingsScreen(viewModel = koinViewModel { parametersOf(deviceId) })
    }
}
