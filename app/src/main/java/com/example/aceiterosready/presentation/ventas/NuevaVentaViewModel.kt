package com.example.aceiterosready.presentation.ventas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.ClienteDto
import com.example.aceiterosready.data.model.LineaVentaRequest
import com.example.aceiterosready.data.model.RefaccionDto
import com.example.aceiterosready.data.model.TallerDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.CatalogRepository
import com.example.aceiterosready.data.repository.UsuarioRepository
import com.example.aceiterosready.data.repository.VentaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

private const val IVA_TASA = 0.16

/** Línea capturada en el mostrador antes de enviarse. */
sealed interface LineaBorrador {
    val key: Long
    val cantidad: Int
    val descripcion: String
    val precioUnitario: Double
    val subtotal: Double get() = redondear(precioUnitario * cantidad)

    data class Refaccion(
        override val key: Long,
        val refaccion: RefaccionDto,
        override val cantidad: Int,
    ) : LineaBorrador {
        override val descripcion: String get() = refaccion.nombre
        override val precioUnitario: Double get() = refaccion.precio
    }

    data class Producto(
        override val key: Long,
        override val descripcion: String,
        override val cantidad: Int,
        override val precioUnitario: Double,
    ) : LineaBorrador
}

internal fun redondear(value: Double): Double = (value * 100).roundToLong() / 100.0

data class NuevaVentaState(
    val loading: Boolean = true,
    val esAdmin: Boolean = false,
    val talleres: List<TallerDto> = emptyList(),
    val tallerId: String? = null,
    val refacciones: List<RefaccionDto> = emptyList(),
    val clientes: List<ClienteDto> = emptyList(),
    val cliente: ClienteDto? = null,
    val lineas: List<LineaBorrador> = emptyList(),
    val descuentoText: String = "",
    val conIva: Boolean = false,
    val cobrarAhora: Boolean = true,
    val metodoPago: String = MetodosPago.TODOS.first(),
    val referencia: String = "",
    val saving: Boolean = false,
    val error: String? = null,
) {
    val subtotal: Double get() = redondear(lineas.sumOf { it.subtotal })
    val descuento: Double get() = descuentoText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val impuestos: Double
        get() = if (conIva) redondear((subtotal - descuento).coerceAtLeast(0.0) * IVA_TASA) else 0.0
    val total: Double get() = redondear(subtotal - descuento + impuestos)

    /** Unidades ya capturadas de una refacción (para no rebasar su stock). */
    fun enCarrito(refaccionId: String): Int = lineas
        .filterIsInstance<LineaBorrador.Refaccion>()
        .filter { it.refaccion.id == refaccionId }
        .sumOf { it.cantidad }
}

class NuevaVentaViewModel(
    private val ventaRepository: VentaRepository,
    private val catalogRepository: CatalogRepository,
    private val usuarioRepository: UsuarioRepository,
    esAdmin: Boolean,
) : ViewModel() {

    private val _state = MutableStateFlow(NuevaVentaState(esAdmin = esAdmin))
    val state: StateFlow<NuevaVentaState> = _state.asStateFlow()

    private var nextKey = 0L

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            if (_state.value.esAdmin) {
                when (val talleres = catalogRepository.listTalleres(activo = true)) {
                    is ApiResult.Success -> _state.update { it.copy(talleres = talleres.data) }
                    else -> _state.update { it.copy(error = talleres.userMessage()) }
                }
            } else {
                loadRefacciones(tallerId = null)
            }
            when (val clientes = usuarioRepository.listClientes()) {
                is ApiResult.Success -> _state.update { it.copy(clientes = clientes.data) }
                else -> Unit
            }
            _state.update { it.copy(loading = false) }
        }
    }

    /** Sólo admin: las refacciones y el stock dependen del taller de la venta. */
    fun selectTaller(taller: TallerDto) {
        if (taller.id == _state.value.tallerId) return
        _state.update {
            it.copy(
                tallerId = taller.id,
                refacciones = emptyList(),
                lineas = it.lineas.filterIsInstance<LineaBorrador.Producto>(),
            )
        }
        viewModelScope.launch { loadRefacciones(taller.id) }
    }

    fun selectCliente(cliente: ClienteDto?) = _state.update { it.copy(cliente = cliente) }

    /** Devuelve un mensaje de validación o `null` si la línea se agregó. */
    fun agregarRefaccion(refaccion: RefaccionDto, cantidad: Int): String? {
        if (cantidad <= 0) return "La cantidad debe ser mayor a cero."
        val disponible = refaccion.stock - _state.value.enCarrito(refaccion.id)
        if (cantidad > disponible) return "Stock insuficiente: quedan $disponible."
        _state.update {
            it.copy(lineas = it.lineas + LineaBorrador.Refaccion(nextKey++, refaccion, cantidad), error = null)
        }
        return null
    }

    fun agregarProducto(descripcion: String, cantidad: Int, precioUnitario: Double): String? {
        if (descripcion.isBlank()) return "Escribe una descripción."
        if (cantidad <= 0) return "La cantidad debe ser mayor a cero."
        if (precioUnitario < 0) return "El precio no puede ser negativo."
        _state.update {
            it.copy(
                lineas = it.lineas + LineaBorrador.Producto(
                    nextKey++,
                    descripcion.trim(),
                    cantidad,
                    redondear(precioUnitario),
                ),
                error = null,
            )
        }
        return null
    }

    fun quitarLinea(key: Long) = _state.update { s -> s.copy(lineas = s.lineas.filterNot { it.key == key }) }

    fun onDescuentoChange(value: String) {
        if (value.isEmpty() || value.matches(Regex("""\d{0,7}(\.\d{0,2})?"""))) {
            _state.update { it.copy(descuentoText = value) }
        }
    }

    fun onIvaChange(value: Boolean) = _state.update { it.copy(conIva = value) }
    fun onCobrarAhoraChange(value: Boolean) = _state.update { it.copy(cobrarAhora = value) }
    fun onMetodoPagoChange(value: String) = _state.update { it.copy(metodoPago = value) }
    fun onReferenciaChange(value: String) {
        if (value.length <= 100) _state.update { it.copy(referencia = value) }
    }

    fun guardar(onCreated: (String) -> Unit) {
        val s = _state.value
        if (s.saving) return
        val error = when {
            s.esAdmin && s.tallerId == null -> "Selecciona el taller de la venta."
            s.lineas.isEmpty() -> "Agrega al menos un concepto."
            s.descuento > s.subtotal -> "El descuento no puede ser mayor al subtotal."
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val result = ventaRepository.crearMostrador(
                tallerId = if (s.esAdmin) s.tallerId else null,
                clienteId = s.cliente?.id,
                lineas = s.lineas.map { it.toRequest() },
                descuento = s.descuento,
                impuestos = s.impuestos,
                metodoPago = s.metodoPago.takeIf { s.cobrarAhora },
                referenciaPago = s.referencia,
            )
            when (result) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    onCreated(result.data.id)
                }
                else -> _state.update { it.copy(saving = false, error = result.userMessage()) }
            }
        }
    }

    private suspend fun loadRefacciones(tallerId: String?) {
        // shortcut: primeras 100 refacciones activas; sin búsqueda remota.
        when (val result = catalogRepository.listRefacciones(activo = true, tallerId = tallerId)) {
            is ApiResult.Success -> _state.update { it.copy(refacciones = result.data) }
            else -> _state.update { it.copy(error = result.userMessage()) }
        }
    }
}

private fun LineaBorrador.toRequest(): LineaVentaRequest = when (this) {
    is LineaBorrador.Refaccion -> LineaVentaRequest(
        tipo = "Refaccion",
        cantidad = cantidad,
        refaccionId = refaccion.id,
    )
    is LineaBorrador.Producto -> LineaVentaRequest(
        tipo = "Producto",
        cantidad = cantidad,
        descripcion = descripcion,
        precioUnitario = precioUnitario,
    )
}
