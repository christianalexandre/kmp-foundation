package com.kmpfoundation.feature.devices.data

import com.kmpfoundation.core.common.result.AppError
import com.kmpfoundation.core.common.result.Outcome
import com.kmpfoundation.core.nativebridge.DeviceScanner
import com.kmpfoundation.core.nativebridge.ScanEvent
import com.kmpfoundation.core.nativebridge.scan
import com.kmpfoundation.feature.devices.domain.Device
import com.kmpfoundation.feature.devices.domain.DeviceRepository
import com.kmpfoundation.feature.devices.domain.DiscoveryEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

/**
 * Guarda o que a busca achou, porque a rota só leva o id (ADR 0010). Em memória: depois de
 * morte de processo, responde `NotFound`.
 */
@Single
class PlatformDeviceRepository(
    private val scanner: DeviceScanner,
) : DeviceRepository {

    private val found = mutableMapOf<String, Device>()

    override fun discover(): Flow<DiscoveryEvent> = scanner.scan().map { event ->
        when (event) {
            is ScanEvent.Found -> {
                val device = Device(event.device.id, event.device.name)
                found[device.id] = device
                DiscoveryEvent.Found(device)
            }

            is ScanEvent.Failed -> DiscoveryEvent.Failed(event.error)
        }
    }

    override suspend fun device(id: String): Outcome<Device> =
        found[id]?.let { Outcome.Success(it) } ?: Outcome.Failure(AppError.NotFound)
}
