package com.kmpfoundation.androidapp.platform

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.TextView

/**
 * Superfície nativa de exemplo: aqui entra a `View` que um SDK entrega (player, mapa). Par
 * do `DevicePreviewView.swift`. Apagar junto com `feature/devices`.
 */
@SuppressLint("ViewConstructor") // Só o código a cria, nunca um layout XML.
class DevicePreviewView(context: Context, deviceId: String) : TextView(context) {
    init {
        text = "View do Android\n$deviceId"
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        setBackgroundColor(Color.DKGRAY)
    }
}
