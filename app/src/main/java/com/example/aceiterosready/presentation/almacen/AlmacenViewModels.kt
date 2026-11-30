package com.example.aceiterosready.presentation.almacen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.MovimientoInventarioDto
import com.example.aceiterosready.data.model.RefaccionDto
import com.example.aceiterosready.data.model.RegisterMovementRequest
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.CatalogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InventarioState(
    val loading: Boolean = true,
    val refacciones: List<RefaccionDto> = emptyList(),
    val query: String = "",
    val tipo: String? = null,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
)

private val comparadorStock = compareBy<RefaccionDto> { it.stock > it.stockMinimo }
    .thenBy { it.nombre.lowercase() }

class InventarioViewModel(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(InventarioState())
    val state: StateFlow<InventarioState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val current = _state.value
            when (val result = catalogRepository.listRefaccionesPaged(
                search = current.query.trim().ifBlank { null },
                tipo = current.tipo,
                activo = true,
            )) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loading = false,
                        refacciones = result.data.items.sortedWith(comparadorStock),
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
            when (val result = catalogRepository.listRefaccionesPaged(
                search = current.query.trim().ifBlank { null },
                tipo = current.tipo,
                activo = true,
                page = current.page + 1,
            )) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        refacciones = (it.refacciones + result.data.items)
                            .sortedWith(comparadorStock),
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


    fun onQueryChange(value: String) {
        _state.update { it.copy(query = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            load()
        }
    }

    fun onTipoChange(tipo: String?) {
        _state.update { it.copy(tipo = tipo) }
        load()
    }
}

data class RefaccionDetalleState(
    val loading: Boolean = true,
    val refaccion: RefaccionDto? = null,
    val movimientos: List<MovimientoInventarioDto> = emptyList(),
    val error: String? = null,
    val message: String? = null,
    val showMovimientoForm: Boolean = false,
    val movimientoTipo: String = "Entrada",
    val movimientoCantidad: String = "",
    val movimientoStockNuevo: String = "",
    val movimientoMotivo: String = "",
    val movimientoFieldError: String? = null,
    val guardandoMovimiento: Boolean = false,
)

class RefaccionDetalleViewModel(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(RefaccionDetalleState())
    val state: StateFlow<RefaccionDetalleState> = _state.asStateFlow()

    private var refaccionId: String? = null

    fun load(id: String) {
        refaccionId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }

            when (val result = catalogRepository.getRefaccion(id)) {
                is ApiResult.Success -> _state.update { it.copy(refaccion = result.data) }
                else -> _state.update {
                    it.copy(loading = false, error = result.userMessage())
                }
            }

            when (val result = catalogRepository.listMovimientos(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, movimientos = result.data)
                }
                else -> _state.update {
                    it.copy(loading = false, error = it.error ?: result.userMessage())
                }
            }

            _state.update { it.copy(loading = false) }
        }
    }

    fun refresh() {
        refaccionId?.let(::load)
    }

    fun abrirMovimiento() = _state.update {
        it.copy(
            showMovimientoForm = true,
            movimientoTipo = "Entrada",
            movimientoCantidad = "",
            movimientoStockNuevo = "",
            movimientoMotivo = "",
            movimientoFieldError = null,
            message = null,
        )
    }

    fun cerrarMovimiento() = _state.update { it.copy(showMovimientoForm = false) }

    fun setMovimientoTipo(tipo: String) = _state.update {
        it.copy(movimientoTipo = tipo, movimientoFieldError = null)
    }

    fun setMovimientoCantidad(value: String) = _state.update {
        it.copy(movimientoCantidad = value.filter(Char::isDigit), movimientoFieldError = null)
    }

    fun setMovimientoStockNuevo(value: String) = _state.update {
        it.copy(movimientoStockNuevo = value.filter(Char::isDigit), movimientoFieldError = null)
    }

    fun setMovimientoMotivo(value: String) = _state.update {
        it.copy(movimientoMotivo = value, movimientoFieldError = null)
    }

    fun guardarMovimiento() {
        val id = refaccionId ?: return
        val current = _state.value
        val esAjuste = current.movimientoTipo == "Ajuste"
        val cantidad = current.movimientoCantidad.toIntOrNull()
        val stockNuevo = current.movimientoStockNuevo.toIntOrNull()

        val fieldError = when {
            current.movimientoMotivo.isBlank() -> "Ingresa el motivo del movimiento."
            esAjuste && stockNuevo == null -> "Ingresa el nuevo stock."
            !esAjuste && (cantidad == null || cantidad <= 0) ->
                "Ingresa una cantidad mayor a cero."
            else -> null
        }
        if (fieldError != null) {
            _state.update { it.copy(movimientoFieldError = fieldError) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(guardandoMovimiento = true, error = null, message = null) }
            val request = RegisterMovementRequest(
                tipo = current.movimientoTipo,
                cantidad = if (esAjuste) null else cantidad,
                stockNuevo = if (esAjuste) stockNuevo else null,
                motivo = current.movimientoMotivo.trim(),
            )
            when (val result = catalogRepository.createMovimiento(id, request)) {
                is ApiResult.Success -> {
                    _state.update {
                        it.copy(
                            guardandoMovimiento = false,
                            refaccion = result.data,
                            showMovimientoForm = false,
                            message = "Movimiento registrado. Stock actualizado.",
                            movimientoFieldError = null,
                        )
                    }
                    load(id)
                }
                else -> _state.update {
                    it.copy(
                        guardandoMovimiento = false,
                        error = result.userMessage(),
                    )
                }
            }
        }
    }
}
