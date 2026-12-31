package com.kmpfoundation.nav

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

/** O sistema guarda a pilha serializada: rota que não volta igual restaura a tela errada. */
class RouteTest {

    @Test
    fun routesSurviveProcessDeath() {
        assertEquals(Route.DeviceList, roundTrip(Route.DeviceList))
        assertEquals(Route.DeviceDetail("a"), roundTrip(Route.DeviceDetail("a")))
        assertEquals(Route.DeviceSettings("a"), roundTrip(Route.DeviceSettings("a")))
    }

    private inline fun <reified T : Route> roundTrip(route: T): T =
        Json.decodeFromString(Json.encodeToString(route))
}
