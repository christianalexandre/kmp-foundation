package com.kmpfoundation.feature.devices.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmpfoundation.core.common.result.AppError
import com.kmpfoundation.core.nativebridge.platformName
import com.kmpfoundation.feature.devices.domain.Device
import com.kmpfoundation.feature.devices.domain.DeviceRepository
import com.kmpfoundation.feature.devices.domain.DiscoveryEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

data class DeviceListUiState(
    val devices: List<Device> = emptyList(),
    val isScanning: Boolean = false,
    val errorMessage: String? = null,
)

@KoinViewModel
class DeviceListViewModel(
    private val repository: DeviceRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(DeviceListUiState())
    val state: StateFlow<DeviceListUiState> = _state.asStateFlow()

    /** Fora do `state` porque não muda. */
    val platform: String = platformName()

    private var scanJob: Job? = null

    fun startScan() {
        if (scanJob?.isActive == true) return
        _state.value = DeviceListUiState(isScanning = true)
        scanJob = viewModelScope.launch {
            repository.discover().collect { event ->
                _state.value = when (event) {
                    is DiscoveryEvent.Found ->
                        _state.value.copy(devices = _state.value.devices + event.device)

                    is DiscoveryEvent.Failed ->
                        _state.value.copy(errorMessage = event.error.toMessage())
                }
            }
            // A coleta terminou sozinha (a busca acabou), não foi cancelada.
            _state.value = _state.value.copy(isScanning = false)
        }
    }

    /** Cancelar o job dispara o `awaitClose` do adapter, e é ele que para a busca nativa. */
    fun stopScan() {
        scanJob?.cancel()
        scanJob = null
        _state.value = _state.value.copy(isScanning = false)
    }
}

private fun AppError.toMessage(): String = when (this) {
    is AppError.Connectivity -> "Sem conexão. Verifique a internet."
    is AppError.NotFound -> "Nada encontrado."
    is AppError.Unauthorized -> "Sua sessão expirou. Entre novamente."
    is AppError.Platform -> "Busca indisponível neste aparelho."
    is AppError.Unexpected -> "Algo deu errado durante a busca."
}
