package com.kmpfoundation.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** O engine entra por parâmetro para o teste usar o `MockEngine`: teste não toca a rede. */
fun createHttpClient(engine: HttpClientEngine): HttpClient = HttpClient(engine) {
    // O padrão é `false`: sem isto, o corpo de um 404 é lido como se fosse a resposta, e o
    // erro que aparece é de serialização.
    expectSuccess = true

    install(ContentNegotiation) {
        // `Any`: há servidor que manda JSON como `text/plain`, e o padrão recusaria.
        json(AppJson, ContentType.Any)
    }
    install(HttpTimeout) {
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
    }
}

/** Campo novo no servidor não pode derrubar o app que já está instalado. */
private val AppJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
}

private const val REQUEST_TIMEOUT_MILLIS = 30_000L
private const val CONNECT_TIMEOUT_MILLIS = 15_000L
