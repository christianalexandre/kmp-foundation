package com.kmpfoundation.androidapp.platform

import android.os.Handler
import android.os.Looper
import com.kmpfoundation.core.nativebridge.CallHandle
import com.kmpfoundation.core.nativebridge.Cancellable
import com.kmpfoundation.core.nativebridge.DeviceScanCallback
import com.kmpfoundation.core.nativebridge.DeviceScanner

/**
 * Simula uma busca, um dispositivo a cada [INTERVAL_MS]; o SDK real entra aqui. A tarefa
 * se reagenda sozinha: sem o `cancel()`, ela continua rodando.
 */
class AndroidDeviceScanner : DeviceScanner {
    private val handler = Handler(Looper.getMainLooper())

    override val isAvailable: Boolean = true

    override fun startScan(callback: DeviceScanCallback): Cancellable {
        var found = 0
        lateinit var tick: Runnable
        tick = Runnable {
            found++
            callback.onDeviceFound("android-$found", "Câmera $found")
            if (found < MAX_DEVICES) {
                handler.postDelayed(tick, INTERVAL_MS)
            } else {
                callback.onFinished(null)
            }
        }
        handler.postDelayed(tick, INTERVAL_MS)

        return CallHandle { handler.removeCallbacks(tick) }
    }

    private companion object {
        const val INTERVAL_MS = 800L
        const val MAX_DEVICES = 5
    }
}
