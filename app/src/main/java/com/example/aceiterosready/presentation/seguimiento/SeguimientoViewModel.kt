package com.example.aceiterosready.presentation.seguimiento

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.OrdenMensajeDto
import com.example.aceiterosready.data.model.SeguimientoOrdenDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.OrdenRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Lado de la conversación según el rol: el cliente habla con "el taller". */
object LadoMensaje {
    const val CLIENTE = "CLIENTE"
    const val TALLER = "TALLER"
}

data class SeguimientoState(
    val loading: Boolean = true,
    val seguimiento: SeguimientoOrdenDto? = null,
    val mensajes: List<OrdenMensajeDto> = emptyList(),
    val borrador: String = "",
    val esHallazgo: Boolean = false,
    val enviando: Boolean = false,
    val error: String? = null,
)

class SeguimientoViewModel(
    private val repository: OrdenRepository,
    private val miLado: String,
) : ViewModel() {

    private val _state = MutableStateFlow(SeguimientoState())
    val state: StateFlow<SeguimientoState> = _state.asStateFlow()

    private var ordenId: String = ""

    fun load(id: String) {
        ordenId = id
        refresh()
    }

    fun refresh() {
        if (ordenId.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            val seguimiento = repository.getSeguimiento(ordenId)
            val mensajes = repository.listMensajes(ordenId)
            _state.update {
                it.copy(
                    loading = false,
                    seguimiento = (seguimiento as? ApiResult.Success)?.data ?: it.seguimiento,
                    mensajes = (mensajes as? ApiResult.Success)?.data ?: it.mensajes,
                    error = when {
                        seguimiento !is ApiResult.Success -> seguimiento.userMessage()
                        mensajes !is ApiResult.Success -> mensajes.userMessage()
                        else -> null
                    },
                )
            }
            marcarRecibidosComoLeidos()
        }
    }

    /** Polling barato: sólo trae mensajes posteriores al último que ya tenemos. */
    fun poll() {
        if (ordenId.isBlank() || _state.value.loading) return
        viewModelScope.launch {
            val since = _state.value.mensajes.lastOrNull()?.createdAt
            val result = repository.listMensajes(ordenId, since)
            if (result is ApiResult.Success && result.data.isNotEmpty()) {
                agregar(result.data)
                marcarRecibidosComoLeidos()
            }
        }
    }

    fun onBorradorChange(value: String) = _state.update { it.copy(borrador = value) }

    fun onHallazgoChange(value: Boolean) = _state.update { it.copy(esHallazgo = value) }

    fun enviar() {
        val current = _state.value
        val cuerpo = current.borrador.trim()
        if (cuerpo.isEmpty() || current.enviando) return
        val hallazgo = current.esHallazgo && miLado == LadoMensaje.TALLER
        viewModelScope.launch {
            _state.update { it.copy(enviando = true, error = null) }
            val result = repository.enviarMensaje(
                ordenId = ordenId,
                cuerpo = cuerpo,
                hallazgo = hallazgo,
                presupuestoVersion = if (hallazgo) {
                    current.seguimiento?.presupuestoVigente?.version
                } else {
                    null
                },
            )
            when (result) {
                is ApiResult.Success -> {
                    agregar(listOf(result.data))
                    _state.update { it.copy(enviando = false, borrador = "", esHallazgo = false) }
                }
                else -> _state.update {
                    it.copy(enviando = false, error = result.userMessage())
                }
            }
        }
    }

    fun clearError() = _state.update { it.copy(error = null) }

    fun esMio(mensaje: OrdenMensajeDto): Boolean = mensaje.autorLado == miLado

    private fun agregar(nuevos: List<OrdenMensajeDto>) {
        _state.update { state ->
            val porId = (state.mensajes + nuevos).associateBy { it.id }
            state.copy(mensajes = porId.values.sortedBy { it.createdAt })
        }
    }

    private fun pendienteDeLeer(mensaje: OrdenMensajeDto): Boolean =
        mensaje.autorLado != miLado && when (miLado) {
            LadoMensaje.CLIENTE -> mensaje.leidoPorClienteEn == null
            else -> mensaje.leidoPorTallerEn == null
        }

    private suspend fun marcarRecibidosComoLeidos() {
        val pendientes = _state.value.mensajes.filter(::pendienteDeLeer)
        if (pendientes.isEmpty()) return
        for (mensaje in pendientes) {
            val result = repository.marcarMensajeLeido(ordenId, mensaje.id)
            if (result is ApiResult.Success) agregar(listOf(result.data))
        }
        _state.update { state ->
            state.copy(
                seguimiento = state.seguimiento?.copy(
                    mensajesNoLeidos = state.mensajes.count(::pendienteDeLeer),
                ),
            )
        }
    }
}
