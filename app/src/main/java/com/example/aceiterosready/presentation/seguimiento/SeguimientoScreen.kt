package com.example.aceiterosready.presentation.seguimiento

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aceiterosready.data.model.OrdenMensajeDto
import com.example.aceiterosready.data.model.SeguimientoOrdenDto
import com.example.aceiterosready.data.model.TimelineItemDto
import com.example.aceiterosready.data.model.UserDto
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.presentation.common.ErrorState
import com.example.aceiterosready.presentation.common.EstadoOrdenChip
import com.example.aceiterosready.presentation.common.EstadosOrden
import com.example.aceiterosready.presentation.common.EstadosPresupuesto
import com.example.aceiterosready.presentation.common.InfoRow
import com.example.aceiterosready.presentation.common.InlineMessage
import com.example.aceiterosready.presentation.common.LoadingState
import com.example.aceiterosready.presentation.common.SectionCard
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.esCliente
import com.example.aceiterosready.presentation.common.formatFecha
import com.example.aceiterosready.presentation.common.formatMoney
import kotlinx.coroutines.delay

private const val POLL_INTERVAL_MS = 10_000L

/**
 * Seguimiento de una orden: estado, ETA, presupuesto vigente, timeline de la
 * máquina de estados y conversación cliente ↔ taller. Mientras la pantalla está
 * visible consulta mensajes nuevos con `since` (no hay push todavía).
 */
@Composable
fun SeguimientoScreen(
    ordenId: String,
    user: UserDto,
    onBack: () -> Unit,
) {
    val miLado = if (user.esCliente()) LadoMensaje.CLIENTE else LadoMensaje.TALLER
    val vm: SeguimientoViewModel = appViewModel {
        SeguimientoViewModel(it.ordenRepository, miLado)
    }
    val state by vm.state.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(ordenId) {
        vm.load(ordenId)
        while (true) {
            delay(POLL_INTERVAL_MS)
            vm.poll()
        }
    }

    // Header (1) + timeline (1) + título de conversación (1) + mensajes.
    val totalItems = 3 + state.mensajes.size
    LaunchedEffect(state.mensajes.size) {
        if (state.mensajes.isNotEmpty()) listState.animateScrollToItem(totalItems - 1)
    }

    ScreenScaffold(
        title = state.seguimiento?.folio?.let { "Seguimiento $it" } ?: "Seguimiento",
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::refresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        val seguimiento = state.seguimiento
        when {
            state.loading && seguimiento == null -> LoadingState(Modifier.padding(padding))
            seguimiento == null -> ErrorState(
                message = state.error ?: "No se pudo cargar el seguimiento.",
                onRetry = vm::refresh,
                modifier = Modifier.padding(padding),
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .imePadding(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item { ResumenCard(seguimiento) }
                    item { TimelineCard(seguimiento.timeline) }
                    item {
                        Text(
                            text = "CONVERSACIÓN CON ${if (miLado == LadoMensaje.CLIENTE) "EL TALLER" else "EL CLIENTE"}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                        if (state.mensajes.isEmpty()) {
                            Text(
                                text = "Aún no hay mensajes. Escribe para resolver dudas sobre la orden.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                    items(state.mensajes, key = { it.id }) { mensaje ->
                        MensajeBubble(mensaje = mensaje, mio = vm.esMio(mensaje))
                    }
                }

                InlineMessage(state.error, isError = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Composer(
                    borrador = state.borrador,
                    enviando = state.enviando,
                    puedeHallazgo = miLado == LadoMensaje.TALLER,
                    esHallazgo = state.esHallazgo,
                    onBorradorChange = vm::onBorradorChange,
                    onHallazgoChange = vm::onHallazgoChange,
                    onEnviar = vm::enviar,
                )
            }
        }
    }
}

@Composable
private fun ResumenCard(seguimiento: SeguimientoOrdenDto) {
    SectionCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = seguimiento.folio,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            EstadoOrdenChip(seguimiento.estadoActual)
        }
        InfoRow("Recepción", formatFecha(seguimiento.fechaRecepcion))
        InfoRow("Entrega estimada", seguimiento.fechaEstimadaEntrega?.let(::formatFecha))
        seguimiento.desviacionDias?.takeIf { it > 0 }?.let {
            InfoRow("Retraso", if (it == 1) "1 día" else "$it días")
        }
        seguimiento.fechaEntrega?.let { InfoRow("Entregada", formatFecha(it)) }
        seguimiento.presupuestoVigente?.let {
            InfoRow(
                "Presupuesto",
                "v${it.version} · ${EstadosPresupuesto.label(it.estado)} · ${formatMoney(it.total)}",
            )
        }
        if (seguimiento.mensajesNoLeidos > 0) {
            InfoRow("Sin leer", "${seguimiento.mensajesNoLeidos} mensaje(s)")
        }
    }
}

@Composable
private fun TimelineCard(timeline: List<TimelineItemDto>) {
    SectionCard(title = "Historial de estados") {
        if (timeline.isEmpty()) {
            Text(
                text = "Sin movimientos registrados.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        timeline.forEachIndexed { index, item ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 5.dp)
                        .size(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (index == timeline.lastIndex) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline
                        },
                        modifier = Modifier.fillMaxSize(),
                    ) {}
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = EstadosOrden.label(item.estado),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = formatFecha(item.fecha),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    item.motivo?.takeIf { it.isNotBlank() }?.let {
                        Text(text = it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun MensajeBubble(mensaje: OrdenMensajeDto, mio: Boolean) {
    val hallazgo = mensaje.tipo == "HALLAZGO"
    val container = when {
        hallazgo -> MaterialTheme.colorScheme.tertiaryContainer
        mio -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val content = when {
        hallazgo -> MaterialTheme.colorScheme.onTertiaryContainer
        mio -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (mio) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Surface(
            color = container,
            contentColor = content,
            shape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = if (mio) 14.dp else 4.dp,
                bottomEnd = if (mio) 4.dp else 14.dp,
            ),
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = when {
                        hallazgo -> "Hallazgo del taller"
                        mensaje.autorLado == LadoMensaje.CLIENTE -> if (mio) "Tú" else "Cliente"
                        else -> if (mio) "Tú (taller)" else "Taller"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(text = mensaje.cuerpo, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = formatFecha(mensaje.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}

@Composable
private fun Composer(
    borrador: String,
    enviando: Boolean,
    puedeHallazgo: Boolean,
    esHallazgo: Boolean,
    onBorradorChange: (String) -> Unit,
    onHallazgoChange: (Boolean) -> Unit,
    onEnviar: () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
        if (puedeHallazgo) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = esHallazgo, onCheckedChange = onHallazgoChange)
                Text(
                    text = "Registrar como hallazgo (justifica el presupuesto)",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = borrador,
                onValueChange = { if (it.length <= 2000) onBorradorChange(it) },
                placeholder = { Text("Escribe un mensaje…") },
                modifier = Modifier.weight(1f),
                maxLines = 4,
                enabled = !enviando,
            )
            IconButton(
                onClick = onEnviar,
                enabled = !enviando && borrador.isNotBlank(),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
            }
        }
    }
}
