package com.kmpfoundation.nav

import kotlinx.serialization.Serializable

/**
 * Destinos do app. Carregam **id, nunca objeto**: a rota precisa ser reconstruída depois de
 * morte de processo. Não há pilha aqui, ela é a da plataforma (ADR 0007).
 */
@Serializable
sealed interface Route {

    @Serializable
    data object Devices : Route

    /** Desenhada pela **plataforma**: não existe composable para ela. */
    @Serializable
    data class DeviceDetail(val deviceId: String) : Route

    /** Aberta pela lista ou pela tela nativa; a casca não distingue. */
    @Serializable
    data class DeviceSettings(val deviceId: String) : Route

    /** `true` quando quem desenha é a plataforma. A casca lê isto para saber o que montar. */
    val isNative: Boolean
        get() = this is DeviceDetail
}
