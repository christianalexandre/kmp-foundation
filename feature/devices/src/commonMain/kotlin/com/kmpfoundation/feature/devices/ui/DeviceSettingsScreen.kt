package com.kmpfoundation.feature.devices.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kmpfoundation.core.ui.designsystem.theme.AppSpacing
import com.kmpfoundation.feature.devices.presentation.DeviceSettingsUiState
import com.kmpfoundation.feature.devices.presentation.DeviceSettingsViewModel

@Composable
fun DeviceSettingsScreen(viewModel: DeviceSettingsViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        when (val current = state) {
            is DeviceSettingsUiState.Loading -> CircularProgressIndicator()

            is DeviceSettingsUiState.Content -> {
                Text(current.device.name, style = MaterialTheme.typography.titleMedium)
                Text("id ${current.device.id}", style = MaterialTheme.typography.bodySmall)
                Text(
                    "O nome não veio na rota, que carrega só o id (ADR 0010). Esta tela o " +
                        "buscou no repositório, que vive com o app.",
                    modifier = Modifier.padding(top = AppSpacing.sm),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            is DeviceSettingsUiState.Error -> Text(current.message)
        }
    }
}
