package com.kmpfoundation.androidapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.viewinterop.AndroidView
import com.kmpfoundation.androidapp.platform.DevicePreviewView
import com.kmpfoundation.ui.App

/** A única Activity: a pilha é do `NavHost`, dentro do [App] (ADR 0010). */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            App(
                devicePreview = { deviceId, modifier ->
                    AndroidView(factory = { DevicePreviewView(it, deviceId) }, modifier = modifier)
                },
            )
        }
    }
}
