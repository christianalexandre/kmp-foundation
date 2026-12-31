package com.kmpfoundation.di

import com.kmpfoundation.core.nativebridge.DeviceScanner
import com.kmpfoundation.feature.devices.di.DevicesModule
import org.koin.core.annotation.KoinApplication
import org.koin.dsl.module
import org.koin.plugin.module.dsl.startKoin

/** Uma linha por feature: módulo fora da lista não entra no grafo (ADR 0009). */
@KoinApplication(modules = [DevicesModule::class])
internal object AppKoin

/**
 * A casca chama uma vez por processo, no dono da aplicação (ADR 0003), e entrega o que só
 * ela constrói. Devolve `Unit` para nenhum tipo do Koin chegar às cascas.
 */
fun initKoin(deviceScanner: DeviceScanner) {
    startKoin<AppKoin> {
        modules(module { single<DeviceScanner> { deviceScanner } })
    }
}
