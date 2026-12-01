package com.example.aceiterosready.presentation.cancelaciones

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.SolicitudCancelacionDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.OrdenRepository
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.presentation.common.AppCard
import com.example.aceiterosready.presentation.common.EstadoOrdenChip
import com.example.aceiterosready.presentation.common.EstadosSolicitudCancelacion
import com.example.aceiterosready.presentation.common.InfoRow
import com.example.aceiterosready.presentation.common.InlineMessage
import com.example.aceiterosready.presentation.common.ListState
import com.example.aceiterosready.presentation.common.MotivoDialog
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.formatFecha
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SolicitudesCancelacionState(
    val loading: Boolean = true,
    val items: List<SolicitudCancelacionDto> = emptyList(),
    val estado: String? = EstadosSolicitudCancelacion.PENDIENTE,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val saving: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

class SolicitudesCancelacionViewModel(
    private val repository: OrdenRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SolicitudesCancelacionState())
    val state: StateFlow<SolicitudesCancelacionState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.listSolicitudesCancelacion(estado = _state.value.estado)) {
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
            when (
                val result = repository.listSolicitudesCancelacion(
                    estado = current.estado,
                    page = current.page + 1,
                )
            ) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        items = it.items + result.data.items,
                        page = result.data.meta?.page ?: it.page,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update { it.copy(loadingMore = false, error = result.userMessage()) }
            }
        }
    }

    fun resolver(solicitud: SolicitudCancelacionDto, aceptar: Boolean, comentario: String) {
        if (_state.value.saving) return
        viewModelScope.launch {
            _state.update { it.copy(saving = true, message = null, error = null) }
            when (val result = repository.resolverCancelacion(solicitud.id, aceptar, comentario)) {
                is ApiResult.Success -> {
                    val folio = solicitud.orden?.folio ?: "la orden"
                    _state.update { state ->
                        state.copy(
                            saving = false,
                            message = if (aceptar) "$folio cancelada." else "Solicitud de $folio rechazada.",
                            // En el filtro "Pendiente" la solicitud resuelta sale de la lista.
                            items = if (state.estado == EstadosSolicitudCancelacion.PENDIENTE) {
                                state.items.filterNot { it.id == solicitud.id }
                            } else {
                                state.items.map { if (it.id == solicitud.id) result.data else it }
                            },
                        )
                    }
                }
                else -> _state.update { it.copy(saving = false, error = result.userMessage()) }
            }
        }
    }
}

/** Bandeja de recepción/admin: solicitudes de cancelación de los mecánicos. */
@Composable
fun SolicitudesCancelacionScreen(
    onVerOrden: (String) -> Unit,
) {
    val vm: SolicitudesCancelacionViewModel = appViewModel {
        SolicitudesCancelacionViewModel(it.ordenRepository)
    }
    val state by vm.state.collectAsState()
    var resolviendo by remember { mutableStateOf<Pair<SolicitudCancelacionDto, Boolean>?>(null) }

    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(
        title = "Cancelaciones",
        actions = {
            IconButton(onClick = vm::load) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EstadosSolicitudCancelacion.TODOS.forEach { estado ->
                    FilterChip(
                        selected = state.estado == estado,
                        onClick = { vm.setEstado(estado) },
                        label = { Text(if (estado == EstadosSolicitudCancelacion.PENDIENTE) "Pendientes" else estado + "s") },
                    )
                }
                FilterChip(
                    selected = state.estado == null,
                    onClick = { vm.setEstado(null) },
                    label = { Text("Todas") },
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InlineMessage(state.message)
                if (state.items.isNotEmpty()) InlineMessage(state.error, isError = true)
            }

            ListState(
                loading = state.loading,
                error = state.error,
                isEmpty = state.items.isEmpty(),
                onRetry = vm::load,
                emptyTitle = "Sin solicitudes",
                emptyMessage = "Aquí llegan las cancelaciones que piden los mecánicos.",
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.items, key = { it.id }) { solicitud ->
                        SolicitudCard(
                            solicitud = solicitud,
                            saving = state.saving,
                            onVerOrden = { onVerOrden(solicitud.ordenId) },
                            onAceptar = { resolviendo = solicitud to true },
                            onRechazar = { resolviendo = solicitud to false },
                        )
                    }
                    if (state.hasMore || state.loadingMore) {
                        item {
                            Button(
                                onClick = vm::loadMore,
                                enabled = !state.loadingMore,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (state.loadingMore) "Cargando…" else "Cargar más")
                            }
                        }
                    }
                }
            }
        }
    }

    resolviendo?.let { (solicitud, aceptar) ->
        val folio = solicitud.orden?.folio ?: "la orden"
        MotivoDialog(
            title = if (aceptar) "Cancelar $folio" else "Rechazar solicitud",
            text = if (aceptar) {
                "La orden pasará a Cancelado, se liberará su estación y se devolverá el inventario."
            } else {
                "La orden sigue su curso y el mecánico verá tu comentario."
            },
            label = "Comentario (opcional)",
            confirmText = if (aceptar) "Aceptar y cancelar" else "Rechazar",
            required = false,
            onConfirm = { comentario ->
                vm.resolver(solicitud, aceptar, comentario)
                resolviendo = null
            },
            onDismiss = { resolviendo = null },
        )
    }
}

@Composable
private fun SolicitudCard(
    solicitud: SolicitudCancelacionDto,
    saving: Boolean,
    onVerOrden: () -> Unit,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit,
) {
    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onVerOrden) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = solicitud.orden?.folio ?: "Orden",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                solicitud.orden?.estado?.let { EstadoOrdenChip(it) }
            }
            Text(text = "“${solicitud.motivo}”", style = MaterialTheme.typography.bodyMedium)
            InfoRow("Solicitada", formatFecha(solicitud.createdAt))
            if (solicitud.estado != EstadosSolicitudCancelacion.PENDIENTE) {
                InfoRow("Resolución", "${solicitud.estado} · ${formatFecha(solicitud.resueltaEn)}")
                solicitud.resolucionComentario?.let { InfoRow("Comentario", it) }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onRechazar,
                        enabled = !saving,
                        modifier = Modifier.weight(1f),
                    ) { Text("Rechazar") }
                    Button(
                        onClick = onAceptar,
                        enabled = !saving,
                        modifier = Modifier.weight(1f),
                    ) { Text("Aceptar") }
                }
            }
        }
    }
}
