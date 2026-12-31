package com.kmpfoundation.core.network.di

import com.kmpfoundation.core.network.createHttpClient
import com.kmpfoundation.core.network.platformHttpEngine
import io.ktor.client.HttpClient
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module
class NetworkModule {

    /** Um por app: cada `HttpClient` abre o próprio pool de conexões (ADR 0003). */
    @Single
    fun httpClient(): HttpClient = createHttpClient(platformHttpEngine())
}
