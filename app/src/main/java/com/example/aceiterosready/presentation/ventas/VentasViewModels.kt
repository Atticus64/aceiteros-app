package com.example.aceiterosready.presentation.ventas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.VentaDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.VentaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object EstadosVenta {
    const val PENDIENTE = "Pendiente"
    const val PAGADA = "Pagada"
    const val CANCELADA = "Cancelada"
    const val DEVUELTA = "Devuelta"

    val TODOS = listOf(PENDIENTE, PAGADA, CANCELADA, DEVUELTA)
}

object MetodosPago {
    val TODOS = listOf("Efectivo", "Tarjeta", "Transferencia")
}

// ---------- Lista ----------

data class VentasState(
    val loading: Boolean = true,
    val items: List<VentaDto> = emptyList(),
    val estado: String? = EstadosVenta.PENDIENTE,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
)

class VentasViewModel(
    private val repository: VentaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VentasState())
    val state: StateFlow<VentasState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.listVentas(estado = _state.value.estado)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loading = false,
                        items = result.data.items,
                        page = result.data.meta?.page ?: 1,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update { it.copy(loading = false, error = result.userMessage()) }
            }
        }
    }

    fun setEstado(estado: String?) {
        if (estado == _state.value.estado) return
        _state.update { it.copy(estado = estado, items = emptyList()) }
        load()
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasMore || current.loadingMore) return
        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            when (val result = repository.listVentas(estado = current.estado, page = current.page + 1)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        items = it.items + result.data.items,
                        page = result.data.meta?.page ?: it.page,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update {
                    it.copy(loadingMore = false, error = result.userMessage())
                }
            }
        }
    }
}

// ---------- Detalle / cobro ----------

data class VentaDetalleState(
    val loading: Boolean = true,
    val venta: VentaDto? = null,
    val saving: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

class VentaDetalleViewModel(
    private val repository: VentaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(VentaDetalleState())
    val state: StateFlow<VentaDetalleState> = _state.asStateFlow()

    private var ventaId: String = ""

    fun load(id: String) {
        ventaId = id
        refresh()
    }

    fun refresh() {
        if (ventaId.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.getVenta(ventaId)) {
                is ApiResult.Success -> _state.update { it.copy(loading = false, venta = result.data) }
                else -> _state.update { it.copy(loading = false, error = result.userMessage()) }
            }
        }
    }

    fun registrarPago(metodoPago: String, referencia: String?) =
        mutate("Pago registrado.") { repository.registrarPago(ventaId, metodoPago, referencia) }

    fun cancelar(motivo: String) =
        mutate("Venta cancelada.") { repository.cancelar(ventaId, motivo.trim()) }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }

    private fun mutate(okMessage: String, call: suspend () -> ApiResult<VentaDto>) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true, message = null, error = null) }
            when (val result = call()) {
                is ApiResult.Success -> _state.update {
                    it.copy(saving = false, venta = result.data, message = okMessage)
                }
                else -> _state.update { it.copy(saving = false, error = result.userMessage()) }
            }
        }
    }
}
