package com.kmpfoundation.nav

/**
 * O título de cada destino, lido também pelas telas nativas das duas cascas.
 * A raiz não tem cabeçalho, então o título dela não aparece.
 */
fun titleOf(route: Route): String = when (route) {
    is Route.Devices -> "Dispositivos"

    // O id como título é o que a rota carrega — ADR 0007: rota leva id, não objeto.
    // Um app real trocaria isto pelo nome, que ele busca no repositório.
    is Route.DeviceDetail -> route.deviceId

    is Route.DeviceSettings -> "Ajustes"
}
