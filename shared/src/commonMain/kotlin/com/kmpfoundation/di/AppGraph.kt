package com.kmpfoundation.di

import com.kmpfoundation.core.nativebridge.DeviceScanner
import com.kmpfoundation.feature.devices.di.DevicesGraph

/**
 * Composition root, uma linha por feature (ADR 0001). É o único escopo que atravessa as
 * telas: cada destino é uma raiz Compose própria (ADR 0003 e 0007).
 */
class AppGraph(
    deviceScanner: DeviceScanner,
) {
    val devices: DevicesGraph = DevicesGraph(deviceScanner)
}
