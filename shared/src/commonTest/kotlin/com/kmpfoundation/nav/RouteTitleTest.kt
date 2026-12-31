package com.kmpfoundation.nav

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** O título é de `commonMain` para as duas plataformas dizerem a mesma coisa. */
class RouteTitleTest {

    @Test
    fun everyDestinationHasATitle() {
        val routes = listOf(
            Route.Devices,
            Route.DeviceDetail("cam-1"),
            Route.DeviceSettings("cam-1"),
        )

        routes.forEach { route ->
            assertTrue(titleOf(route).isNotBlank(), "sem título: $route")
        }
    }

    @Test
    fun theNativeDestinationIsTitledByTheIdTheRouteCarries() {
        // A rota leva id, não objeto (ADR 0007) — então é o id que o cabeçalho tem
        // para mostrar. Um app real trocaria pelo nome buscado no repositório.
        assertEquals("cam-1", titleOf(Route.DeviceDetail("cam-1")))
    }
}
