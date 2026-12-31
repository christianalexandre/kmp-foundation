package com.kmpfoundation.di

import com.kmpfoundation.core.testing.FakeDeviceScanner
import com.kmpfoundation.feature.devices.domain.DeviceRepository
import com.kmpfoundation.feature.devices.presentation.DeviceListViewModel
import com.kmpfoundation.feature.devices.presentation.DeviceSettingsViewModel
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.mp.KoinPlatform
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame

@OptIn(ExperimentalCoroutinesApi::class)
class AppKoinTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
        initKoin(deviceScanner = FakeDeviceScanner())
    }

    // O Koin guarda o grafo num contexto global: sem o stopKoin, o próximo teste não sobe.
    @AfterTest
    fun tearDown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    /**
     * Todo ViewModel do app entra aqui. O plugin confere o grafo ao compilar, mas o build
     * incremental pode pular essa conferência; este teste, não (ADR 0009).
     */
    @Test
    fun everyViewModelResolves() {
        val koin = KoinPlatform.getKoin()

        assertNotNull(koin.get<DeviceListViewModel>())
        assertNotNull(koin.get<DeviceSettingsViewModel> { parametersOf("a") })
    }

    /** Se virar uma instância por tela, os ajustes deixam de achar o dispositivo. */
    @Test
    fun theDeviceRepositoryIsTheSameForEveryScreen() {
        val koin = KoinPlatform.getKoin()

        assertSame(koin.get<DeviceRepository>(), koin.get<DeviceRepository>())
    }

    /** Uma instância por repositório abriria um pool de conexões para cada um. */
    @Test
    fun theHttpClientIsSharedByTheWholeApp() {
        val koin = KoinPlatform.getKoin()

        assertSame(koin.get<HttpClient>(), koin.get<HttpClient>())
    }
}
