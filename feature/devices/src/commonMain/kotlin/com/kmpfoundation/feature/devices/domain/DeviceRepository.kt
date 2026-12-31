package com.kmpfoundation.feature.devices.domain

import com.kmpfoundation.core.common.result.AppError
import com.kmpfoundation.core.common.result.Outcome
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    /**
     * Fluxo frio: a busca começa quando alguém coleta e **para quando a coleta
     * para**. Cancelar o coletor é o que desliga o recurso nativo.
     */
    fun discover(): Flow<DiscoveryEvent>

    /** Pelo id, porque é só o que a rota carrega (ADR 0010). */
    suspend fun device(id: String): Outcome<Device>
}

sealed interface DiscoveryEvent {
    data class Found(val device: Device) : DiscoveryEvent
    data class Failed(val error: AppError) : DiscoveryEvent
}
