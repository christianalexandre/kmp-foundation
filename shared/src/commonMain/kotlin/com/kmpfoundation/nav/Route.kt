package com.kmpfoundation.nav

import kotlinx.serialization.Serializable

/**
 * Destinos do app. Carregam **id, nunca objeto**: o `NavHost` serializa a rota e a
 * reconstrói depois de morte de processo (ADR 0010).
 */
sealed interface Route {

    @Serializable
    data object DeviceList : Route

    @Serializable
    data class DeviceDetail(val deviceId: String) : Route

    @Serializable
    data class DeviceSettings(val deviceId: String) : Route
}
