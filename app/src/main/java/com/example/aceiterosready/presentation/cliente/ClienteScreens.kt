package com.example.aceiterosready.presentation.cliente

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import com.example.aceiterosready.presentation.common.AppCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.example.aceiterosready.data.model.EventoHistorialDto
import com.example.aceiterosready.data.model.PresupuestoDto
import com.example.aceiterosready.data.model.VehiculoDto
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.presentation.common.ConfirmDialog
import com.example.aceiterosready.presentation.common.DetalleOrdenItem
import com.example.aceiterosready.presentation.common.EstadosPresupuesto
import com.example.aceiterosready.presentation.common.PresupuestoCard
import com.example.aceiterosready.presentation.common.SectionCard
import com.example.aceiterosready.presentation.common.formatCantidad
import com.example.aceiterosready.presentation.common.EstadoOrdenChip
import com.example.aceiterosready.presentation.common.EstadosOrden
import com.example.aceiterosready.presentation.common.ErrorState
import com.example.aceiterosready.presentation.common.InlineMessage
import com.example.aceiterosready.presentation.common.InfoRow
import com.example.aceiterosready.presentation.common.ListState
import com.example.aceiterosready.presentation.common.LoadingState
import com.example.aceiterosready.presentation.common.OrdenResumenCard
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.formatFecha
import com.example.aceiterosready.presentation.common.formatMoney
import com.example.aceiterosready.presentation.common.nombreCompleto

@Composable
fun MisVehiculosScreen(
    onVer: (String) -> Unit,
) {
    val vm: MisVehiculosViewModel = appViewModel {
        MisVehiculosViewModel(it.catalogRepository)
    }
    val state by vm.state.collectAsState()

    ScreenScaffold(
        title = "Mis vehículos",
        actions = {
            IconButton(onClick = vm::load) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            ListState(
                loading = state.loading,
                error = state.error,
                isEmpty = state.vehiculos.isEmpty(),
                onRetry = vm::load,
                emptyTitle = "Sin vehículos registrados",
                emptyMessage = "El taller vinculará tus vehículos cuando registres una orden.",
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.vehiculos, key = { it.id }) { vehiculo ->
                        VehiculoClienteCard(
                            vehiculo = vehiculo,
                            onClick = { onVer(vehiculo.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VehiculoClienteCard(
    vehiculo: VehiculoDto,
    onClick: () -> Unit,
) {
    AppCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = vehiculo.placa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = vehiculo.anio.toString(),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            Text(
                text = "${vehiculo.marca} ${vehiculo.modelo}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = "${vehiculo.kilometraje} km · ${vehiculo.color ?: "Sin color"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MiVehiculoDetalleScreen(
    vehiculoId: String,
    onBack: () -> Unit,
    onVerOrden: (String) -> Unit,
    onVerFactura: (String) -> Unit,
) {
    val vm: MiVehiculoDetalleViewModel = appViewModel {
        MiVehiculoDetalleViewModel(it.portalClienteRepository)
    }
    val state by vm.state.collectAsState()

    LaunchedEffect(vehiculoId) { vm.load(vehiculoId) }

    ScreenScaffold(
        title = state.historial?.vehiculo?.placa ?: "Vehículo",
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::refresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        val historial = state.historial

        when {
            state.loading && historial == null -> LoadingState(Modifier.padding(padding))
            historial == null -> ErrorState(
                message = state.error ?: "No se pudo cargar el vehículo.",
                onRetry = vm::refresh,
                modifier = Modifier.padding(padding),
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val vehiculo = historial.vehiculo
                val resumen = historial.resumen

                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${vehiculo.marca} ${vehiculo.modelo}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        InfoRow("Placa", vehiculo.placa)
                        InfoRow("VIN", vehiculo.vin)
                        InfoRow("Año", vehiculo.anio.toString())
                        InfoRow("Color", vehiculo.color)
                        InfoRow("Kilometraje", "${vehiculo.kilometraje} km")
                    }
                }

                SectionCard(title = "Resumen") {
                    InfoRow("Última orden", resumen.ultimaOrden)
                    InfoRow("Servicios", resumen.totalServicios.toString())
                    InfoRow("Total invertido", formatMoney(resumen.totalInvertido))
                    val proximo = resumen.proximoServicioEstimado
                    InfoRow(
                        "Próximo servicio",
                        proximo?.let { p ->
                            listOfNotNull(
                                p.servicio,
                                p.km?.let { km -> (if (p.aproximado) "≈ " else "") + "$km km" },
                                p.fecha?.let { f -> formatFecha(f).substringBefore(' ') },
                            ).joinToString(" · ")
                        } ?: "Sin estimación",
                    )
                }

                Text(
                    text = "Historial",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                if (historial.eventos.isEmpty()) {
                    Text(
                        text = "Este vehículo todavía no tiene órdenes ni facturas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    historial.eventos.forEach { evento ->
                        val destino: (() -> Unit)? = when {
                            evento.tipo == "FACTURA" && evento.ventaId != null ->
                                { { onVerFactura(evento.ventaId) } }
                            evento.ordenId != null -> { { onVerOrden(evento.ordenId) } }
                            else -> null
                        }
                        EventoHistorialCard(evento = evento, onClick = destino)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventoHistorialCard(
    evento: EventoHistorialDto,
    onClick: (() -> Unit)?,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = (if (evento.tipo == "FACTURA") "Factura " else "Orden ") + evento.folio,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                evento.estado?.let { EstadoOrdenChip(it) }
            }
            Text(
                text = "${formatFecha(evento.fecha)} · ${formatMoney(evento.total)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            evento.detalles.forEach { detalle ->
                Text(
                    text = "• ${formatCantidad(detalle.cantidad)} × ${detalle.descripcion}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
fun MisOrdenesScreen(
    onVer: (String) -> Unit,
) {
    val vm: MisOrdenesViewModel = appViewModel {
        MisOrdenesViewModel(it.ordenRepository)
    }
    val state by vm.state.collectAsState()

    ScreenScaffold(
        title = "Mis órdenes",
        actions = {
            IconButton(onClick = vm::load) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            ListState(
                loading = state.loading,
                error = state.error,
                isEmpty = state.ordenes.isEmpty(),
                onRetry = vm::load,
                emptyTitle = "Sin órdenes",
                emptyMessage = "Aquí verás el seguimiento de tus mantenimientos.",
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.ordenes, key = { it.id }) { orden ->
                        OrdenResumenCard(
                            orden = orden,
                            onClick = { onVer(orden.id) },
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
}

@Composable
fun MiOrdenDetalleScreen(
    ordenId: String,
    onBack: () -> Unit,
    onSeguimiento: () -> Unit,
) {
    val vm: MiOrdenDetalleViewModel = appViewModel {
        MiOrdenDetalleViewModel(it.ordenRepository)
    }
    val state by vm.state.collectAsState()
    var showAprobar by remember { mutableStateOf(false) }
    var showRechazar by remember { mutableStateOf(false) }

    LaunchedEffect(ordenId) { vm.load(ordenId) }

    ScreenScaffold(
        title = state.orden?.folio ?: "Mi orden",
        onBack = onBack,
        actions = {
            IconButton(onClick = onSeguimiento) {
                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "Seguimiento y mensajes")
            }
            IconButton(onClick = vm::refresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        val orden = state.orden

        when {
            state.loading && orden == null -> LoadingState(Modifier.padding(padding))
            orden == null -> ErrorState(
                message = state.error ?: "No se pudo cargar la orden.",
                onRetry = vm::refresh,
                modifier = Modifier.padding(padding),
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                InlineMessage(state.message)
                InlineMessage(state.error, isError = true)

                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = orden.folio,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            EstadoOrdenChip(orden.estado)
                        }
                        InfoRow("Vehículo", orden.vehiculo?.let {
                            "${it.marca} ${it.modelo} · ${it.placa}"
                        })
                        InfoRow("Taller", orden.taller?.nombre)
                        InfoRow("Mecánico", orden.mecanico?.nombreCompleto())
                        InfoRow("Recepción", formatFecha(orden.fechaRecepcion))
                        InfoRow("Entrega estimada", formatFecha(orden.fechaEstimadaEntrega))
                        InfoRow("Entrega", formatFecha(orden.fechaEntrega))
                        InfoRow("Kilometraje", orden.kilometrajeIngreso?.let { "$it km" })
                        InfoRow("Diagnóstico", orden.diagnostico)
                        InfoRow("Total", formatMoney(orden.total))
                    }
                }

                val presupuesto = state.presupuesto
                if (presupuesto != null) {
                    PresupuestoCard(presupuesto = presupuesto) {
                        if (presupuesto.estado == EstadosPresupuesto.PENDIENTE) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { showRechazar = true },
                                    enabled = !state.resolviendo,
                                    modifier = Modifier.weight(1f),
                                ) { Text("Rechazar") }
                                Button(
                                    onClick = { showAprobar = true },
                                    enabled = !state.resolviendo,
                                    modifier = Modifier.weight(1f),
                                ) { Text("Aprobar") }
                            }
                        }
                    }
                }

                if (orden.estado == EstadosOrden.LISTO_ENTREGA) {
                    Button(
                        onClick = vm::confirmarEntrega,
                        enabled = !state.confirmando,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            if (state.confirmando) {
                                "Confirmando…"
                            } else {
                                "Confirmar entrega"
                            },
                        )
                    }
                }

                Text(
                    text = "Seguimiento",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                TimelineOrden(orden.estado)

                Text(
                    text = "Operaciones realizadas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )

                if (state.detalles.isEmpty()) {
                    Text(
                        text = "Todavía no se han registrado operaciones en esta orden.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    state.detalles.forEach { detalle ->
                        DetalleOrdenItem(detalle = detalle)
                    }
                }
            }
        }
    }

    PresupuestoDialogs(
        presupuesto = state.presupuesto,
        showAprobar = showAprobar,
        showRechazar = showRechazar,
        onAprobar = {
            showAprobar = false
            vm.aprobarPresupuesto()
        },
        onRechazar = { motivo, accion ->
            showRechazar = false
            vm.rechazarPresupuesto(motivo, accion)
        },
        onDismiss = {
            showAprobar = false
            showRechazar = false
        },
    )
}

@Composable
private fun PresupuestoDialogs(
    presupuesto: PresupuestoDto?,
    showAprobar: Boolean,
    showRechazar: Boolean,
    onAprobar: () -> Unit,
    onRechazar: (motivo: String, accion: String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (presupuesto == null) return
    if (showAprobar) {
        ConfirmDialog(
            title = "Aprobar presupuesto",
            text = "Autorizas un total de ${formatMoney(presupuesto.total)} (versión ${presupuesto.version}). El taller iniciará la reparación.",
            confirmText = "Aprobar",
            onConfirm = onAprobar,
            onDismiss = onDismiss,
        )
    }
    if (showRechazar) {
        var motivo by remember { mutableStateOf("") }
        var accion by remember { mutableStateOf("RECOTIZAR") }
        val motivoValido = motivo.trim().length >= 3
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Rechazar presupuesto") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = motivo,
                        onValueChange = { motivo = it.take(500) },
                        label = { Text("Motivo") },
                        minLines = 2,
                        isError = motivo.isNotEmpty() && !motivoValido,
                        supportingText = { Text("Mínimo 3 caracteres.") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("¿Qué hacemos con la orden?", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = accion == "RECOTIZAR",
                            onClick = { accion = "RECOTIZAR" },
                            label = { Text("Recotizar") },
                        )
                        FilterChip(
                            selected = accion == "CANCELAR",
                            onClick = { accion = "CANCELAR" },
                            label = { Text("Cancelar orden") },
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onRechazar(motivo, accion) },
                    enabled = motivoValido,
                ) { Text("Rechazar") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Volver") } },
        )
    }
}

@Composable
private fun TimelineOrden(estado: String) {
    if (estado == EstadosOrden.CANCELADO) {
        Text(
            text = "La orden fue cancelada.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )
        return
    }

    val flujo = listOf(
        EstadosOrden.RECEPCION,
        EstadosOrden.DIAGNOSTICO,
        EstadosOrden.EN_REPARACION,
        EstadosOrden.CONTROL_CALIDAD,
        EstadosOrden.LISTO_ENTREGA,
        EstadosOrden.ENTREGADO,
    )
    val currentIndex = flujo.indexOf(estado)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        flujo.forEachIndexed { index, paso ->
            val alcanzado = currentIndex >= index
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = if (alcanzado) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = CircleShape,
                        ),
                )
                Text(
                    text = EstadosOrden.label(paso),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (paso == estado) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (alcanzado) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}

@Composable
fun FacturasScreen(
    onVer: (String) -> Unit,
) {
    val vm: FacturasViewModel = appViewModel {
        FacturasViewModel(it.portalClienteRepository)
    }
    val state by vm.state.collectAsState()

    ScreenScaffold(
        title = "Mis facturas",
        actions = {
            IconButton(onClick = vm::load) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            ListState(
                loading = state.loading,
                error = state.error,
                isEmpty = state.facturas.isEmpty(),
                onRetry = vm::load,
                emptyTitle = "Sin facturas",
                emptyMessage = "Aquí aparecerán los pagos de tus servicios.",
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.facturas, key = { it.id }) { factura ->
                        AppCard(onClick = { onVer(factura.id) }, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = factura.folio,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = formatFecha(factura.pagadaEn ?: factura.fecha),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = formatMoney(factura.total),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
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
}

@Composable
fun FacturaDetalleScreen(
    facturaId: String,
    onBack: () -> Unit,
) {
    val vm: FacturaDetalleViewModel = appViewModel {
        FacturaDetalleViewModel(it.portalClienteRepository)
    }
    val state by vm.state.collectAsState()

    LaunchedEffect(facturaId) { vm.load(facturaId) }

    ScreenScaffold(
        title = state.factura?.folio ?: "Factura",
        onBack = onBack,
    ) { padding ->
        val factura = state.factura
        when {
            state.loading && factura == null -> LoadingState(Modifier.padding(padding))
            factura == null -> ErrorState(
                message = state.error ?: "No se pudo cargar la factura.",
                onRetry = vm::refresh,
                modifier = Modifier.padding(padding),
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionCard(title = "Datos del pago") {
                    InfoRow("Folio", factura.folio)
                    InfoRow("Fecha", formatFecha(factura.fecha))
                    InfoRow("Pagada", formatFecha(factura.pagadaEn))
                    InfoRow("Método de pago", factura.metodoPago)
                }
                SectionCard(title = "Conceptos") {
                    factura.lineas.forEach { linea ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${formatCantidad(linea.cantidad)} × ${linea.descripcion}",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Text(formatMoney(linea.subtotal), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    InfoRow("Subtotal", formatMoney(factura.subtotal))
                    if (factura.descuento > 0) InfoRow("Descuento", formatMoney(factura.descuento))
                    InfoRow("Impuestos", formatMoney(factura.impuestos))
                    InfoRow("Total", formatMoney(factura.total))
                }
            }
        }
    }
}
