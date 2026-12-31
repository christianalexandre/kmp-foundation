package com.kmpfoundation.feature.devices.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kmpfoundation.core.ui.designsystem.theme.AppSpacing

/** O nativo é o retângulo do [preview], que a casca entrega; o resto é Compose (ADR 0010). */
@Composable
fun DeviceDetailScreen(
    deviceId: String,
    preview: @Composable (deviceId: String, modifier: Modifier) -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.md)) {
        preview(deviceId, Modifier.fillMaxWidth().weight(1f))
        Text(text = "Dispositivo $deviceId", style = MaterialTheme.typography.bodySmall)
        Button(onClick = onSettings) { Text("Abrir ajustes") }
    }
}
