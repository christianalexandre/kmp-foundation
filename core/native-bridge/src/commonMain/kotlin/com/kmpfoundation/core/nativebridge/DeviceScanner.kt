package com.kmpfoundation.core.nativebridge

import com.kmpfoundation.core.common.result.AppError
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * A implementação entrega callbacks em série na main, chama `onFinished` no máximo uma
 * vez e nada depois do `cancel()`. Fora disso, o adapter perde evento (guidelines 05).
 */
interface DeviceScanner {
    val isAvailable: Boolean

    fun startScan(callback: DeviceScanCallback): Cancellable
}

interface DeviceScanCallback {
    fun onDeviceFound(id: String, name: String)

    /** [errorMessage] preenchido quando a varredura terminou por falha. */
    fun onFinished(errorMessage: String?)
}

data class DiscoveredDevice(val id: String, val name: String)

sealed interface ScanEvent {
    data class Found(val device: DiscoveredDevice) : ScanEvent
    data class Failed(val error: AppError) : ScanEvent
}

/**
 * Fluxo frio. O `awaitClose` é o que desliga o recurso nativo quando a coleta para;
 * sem ele, a busca segue rodando com a tela fechada.
 */
fun DeviceScanner.scan(): Flow<ScanEvent> = callbackFlow {
    if (!isAvailable) {
        trySend(ScanEvent.Failed(AppError.Platform("busca indisponível nesta plataforma")))
        close()
        return@callbackFlow
    }

    val handle = startScan(
        object : DeviceScanCallback {
            override fun onDeviceFound(id: String, name: String) {
                trySend(ScanEvent.Found(DiscoveredDevice(id, name)))
            }

            override fun onFinished(errorMessage: String?) {
                if (errorMessage != null) {
                    trySend(ScanEvent.Failed(AppError.Platform(errorMessage)))
                }
                close()
            }
        },
    )

    awaitClose { handle.cancel() }
}
