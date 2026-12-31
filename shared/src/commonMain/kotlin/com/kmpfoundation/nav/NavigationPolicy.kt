package com.kmpfoundation.nav

/**
 * **Quem decide para onde ir**; a casca só apresenta (ADR 0007). Função pura, testada em
 * `commonTest`. Decisão que depende de estado mora no ViewModel.
 */
object NavigationPolicy {

    /** Primeira tela do app. A casca a usa quando não há rota a restaurar. */
    val start: Route = Route.Devices

    /** Vai para uma tela **nativa** — a casca descobre isso por [Route.isNative]. */
    fun onDeviceSelected(deviceId: String): Route = Route.DeviceDetail(deviceId)

    /** Chamada da lista e da tela nativa: a decisão é a mesma. */
    fun onDeviceSettings(deviceId: String): Route = Route.DeviceSettings(deviceId)
}
