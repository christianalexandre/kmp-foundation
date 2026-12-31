package com.kmpfoundation.nav

import kotlinx.serialization.json.Json

/** A rota como texto, para o extra do `Intent`. O iOS não usa: recebe a [Route] tipada. */
object RouteCodec {

    private val json = Json { ignoreUnknownKeys = true }

    fun encode(route: Route): String = json.encodeToString(Route.serializer(), route)

    /** @throws IllegalArgumentException se o texto não é uma rota válida. */
    fun decode(text: String): Route = json.decodeFromString(Route.serializer(), text)

    /** Versão tolerante para as bordas: devolve `null` em vez de lançar. */
    fun decodeOrNull(text: String?): Route? =
        text?.let { runCatching { decode(it) }.getOrNull() }
}
