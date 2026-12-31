package com.kmpfoundation.feature.devices.di

import com.kmpfoundation.core.nativebridge.DeviceScanner
import com.kmpfoundation.feature.devices.data.PlatformDeviceRepository
import com.kmpfoundation.feature.devices.domain.DeviceRepository
import com.kmpfoundation.feature.devices.presentation.DeviceListViewModel
import com.kmpfoundation.feature.devices.presentation.DeviceSettingsViewModel

/**
 * O repositório é um só, no escopo de aplicação (ADR 0003); ViewModel sai por factory.
 * Feature de exemplo: apagar a pasta `feature/devices` ao clonar.
 */
class DevicesGraph(
    private val deviceRepository: DeviceRepository,
) {
    constructor(scanner: DeviceScanner) : this(PlatformDeviceRepository(scanner))

    fun listViewModel(): DeviceListViewModel = DeviceListViewModel(deviceRepository)

    fun settingsViewModel(deviceId: String): DeviceSettingsViewModel =
        DeviceSettingsViewModel(deviceId, deviceRepository)
}
