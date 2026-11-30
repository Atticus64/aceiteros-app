package com.example.aceiterosready.presentation.cliente

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.DetalleOrdenDto
import com.example.aceiterosready.data.model.FacturaDto
import com.example.aceiterosready.data.model.HistorialVehiculoDto
import com.example.aceiterosready.data.model.PresupuestoDto
import com.example.aceiterosready.data.model.OrdenDto
import com.example.aceiterosready.data.model.VehiculoDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.CatalogRepository
import com.example.aceiterosready.data.repository.OrdenRepository
import com.example.aceiterosready.data.repository.PortalClienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MisVehiculosState(
    val loading: Boolean = true,
    val vehiculos: List<VehiculoDto> = emptyList(),
    val error: String? = null,
)

class MisVehiculosViewModel(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MisVehiculosState())
    val state: StateFlow<MisVehiculosState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = catalogRepository.listVehiculos()) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, vehiculos = result.data)
                }
                else -> _state.update {
                    it.copy(loading = false, error = result.userMessage())
                }
            }
        }
    }
}

data class MiVehiculoDetalleState(
    val loading: Boolean = true,
    val historial: HistorialVehiculoDto? = null,
    val error: String? = null,
)

class MiVehiculoDetalleViewModel(
    private val portalClienteRepository: PortalClienteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MiVehiculoDetalleState())
    val state: StateFlow<MiVehiculoDetalleState> = _state.asStateFlow()

    private var vehiculoId: String? = null

    fun load(id: String) {
        vehiculoId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = portalClienteRepository.historialVehiculo(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, historial = result.data)
                }
                else -> _state.update {
                    it.copy(loading = false, error = result.userMessage())
                }
            }
        }
    }

    fun refresh() {
        vehiculoId?.let(::load)
    }
}

data class MisOrdenesState(
    val loading: Boolean = true,
    val ordenes: List<OrdenDto> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
)

class MisOrdenesViewModel(
    private val ordenRepository: OrdenRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MisOrdenesState())
    val state: StateFlow<MisOrdenesState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = ordenRepository.listOrdenesPaged()) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loading = false,
                        ordenes = result.data.items,
                        page = result.data.meta?.page ?: 1,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update {
                    it.copy(loading = false, error = result.userMessage())
                }
            }
        }
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasMore || current.loadingMore) return
        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            when (val result = ordenRepository.listOrdenesPaged(page = current.page + 1)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        ordenes = it.ordenes + result.data.items,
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

data class MiOrdenDetalleState(
    val loading: Boolean = true,
    val orden: OrdenDto? = null,
    val detalles: List<DetalleOrdenDto> = emptyList(),
    val presupuesto: PresupuestoDto? = null,
    val error: String? = null,
    val message: String? = null,
    val confirmando: Boolean = false,
    val resolviendo: Boolean = false,
)

class MiOrdenDetalleViewModel(
    private val ordenRepository: OrdenRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MiOrdenDetalleState())
    val state: StateFlow<MiOrdenDetalleState> = _state.asStateFlow()

    private var ordenId: String? = null

    fun load(id: String) {
        ordenId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }

            when (val result = ordenRepository.getOrden(id)) {
                is ApiResult.Success -> _state.update { it.copy(orden = result.data) }
                else -> _state.update {
                    it.copy(loading = false, error = result.userMessage())
                }
            }

            when (val result = ordenRepository.listDetalles(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, detalles = result.data)
                }
                else -> _state.update {
                    it.copy(loading = false, error = it.error ?: result.userMessage())
                }
            }

            when (val result = ordenRepository.getPresupuesto(id)) {
                is ApiResult.Success -> _state.update { it.copy(presupuesto = result.data) }
                else -> _state.update { it.copy(error = it.error ?: result.userMessage()) }
            }

            _state.update { it.copy(loading = false) }
        }
    }

    fun refresh() {
        ordenId?.let(::load)
    }

    fun confirmarEntrega() {
        val id = ordenId ?: return
        viewModelScope.launch {
            _state.update { it.copy(confirmando = true, error = null, message = null) }
            when (val result = ordenRepository.confirmarEntrega(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        confirmando = false,
                        orden = result.data,
                        message = "Entrega confirmada. ¡Gracias!",
                    )
                }
                else -> _state.update {
                    it.copy(confirmando = false, error = result.userMessage())
                }
            }
        }
    }

    fun aprobarPresupuesto() = resolverPresupuesto("Presupuesto aprobado. El taller iniciará la reparación.") {
        ordenRepository.aprobarPresupuesto(it.ordenId, it.version)
    }

    fun rechazarPresupuesto(motivo: String, accion: String) = resolverPresupuesto(
        if (accion == "CANCELAR") "Presupuesto rechazado. La orden se cancelará." else "Presupuesto rechazado. El taller preparará una nueva cotización.",
    ) {
        ordenRepository.rechazarPresupuesto(it.ordenId, it.version, motivo.trim(), accion)
    }

    private fun resolverPresupuesto(
        exito: String,
        call: suspend (PresupuestoDto) -> ApiResult<PresupuestoDto>,
    ) {
        val presupuesto = _state.value.presupuesto ?: return
        viewModelScope.launch {
            _state.update { it.copy(resolviendo = true, error = null, message = null) }
            when (val result = call(presupuesto)) {
                is ApiResult.Success -> {
                    _state.update {
                        it.copy(resolviendo = false, presupuesto = result.data, message = exito)
                    }
                    // La resolución puede mover el estado de la orden (p. ej. cancelarla).
                    when (val orden = ordenRepository.getOrden(presupuesto.ordenId)) {
                        is ApiResult.Success -> _state.update { it.copy(orden = orden.data) }
                        else -> Unit
                    }
                }
                else -> _state.update {
                    it.copy(resolviendo = false, error = result.userMessage())
                }
            }
        }
    }
}

data class FacturasState(
    val loading: Boolean = true,
    val facturas: List<FacturaDto> = emptyList(),
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
)

class FacturasViewModel(
    private val portalClienteRepository: PortalClienteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FacturasState())
    val state: StateFlow<FacturasState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = portalClienteRepository.facturas()) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loading = false,
                        facturas = result.data.items,
                        page = result.data.meta?.page ?: 1,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update { it.copy(loading = false, error = result.userMessage()) }
            }
        }
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasMore || current.loadingMore) return
        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            when (val result = portalClienteRepository.facturas(page = current.page + 1)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        facturas = it.facturas + result.data.items,
                        page = result.data.meta?.page ?: it.page,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update { it.copy(loadingMore = false, error = result.userMessage()) }
            }
        }
    }
}

data class FacturaDetalleState(
    val loading: Boolean = true,
    val factura: FacturaDto? = null,
    val error: String? = null,
)

class FacturaDetalleViewModel(
    private val portalClienteRepository: PortalClienteRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(FacturaDetalleState())
    val state: StateFlow<FacturaDetalleState> = _state.asStateFlow()

    private var facturaId: String? = null

    fun load(id: String) {
        facturaId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = portalClienteRepository.factura(id)) {
                is ApiResult.Success -> _state.update { it.copy(loading = false, factura = result.data) }
                else -> _state.update { it.copy(loading = false, error = result.userMessage()) }
            }
        }
    }

    fun refresh() {
        facturaId?.let(::load)
    }
}
