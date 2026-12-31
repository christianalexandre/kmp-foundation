package com.kmpfoundation.feature.devices.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/** Acha as classes anotadas da feature. Exemplo: apagar com `feature/devices` ao clonar. */
@Module
@ComponentScan("com.kmpfoundation.feature.devices")
class DevicesModule
