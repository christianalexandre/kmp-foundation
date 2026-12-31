package com.kmpfoundation.androidapp

import android.app.Application
import com.kmpfoundation.androidapp.platform.AndroidDeviceScanner
import com.kmpfoundation.di.initKoin

/** Dono do grafo no Android: uma vez por processo, e nunca numa Activity (ADR 0003). */
class KmpFoundationApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(deviceScanner = AndroidDeviceScanner())
    }
}
