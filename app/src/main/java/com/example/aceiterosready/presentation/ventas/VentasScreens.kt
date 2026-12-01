package com.example.aceiterosready.presentation.ventas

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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aceiterosready.data.model.VentaDto
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.presentation.common.AppCard
import com.example.aceiterosready.presentation.common.ErrorState
import com.example.aceiterosready.presentation.common.InfoRow
import com.example.aceiterosready.presentation.common.InlineMessage
import com.example.aceiterosready.presentation.common.ListState
import com.example.aceiterosready.presentation.common.LoadingState
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.SectionCard
import com.example.aceiterosready.presentation.common.formatCantidad
import com.example.aceiterosready.presentation.common.formatFecha
import com.example.aceiterosready.presentation.common.formatMoney
import com.example.aceiterosready.ui.theme.LocalBrandColors

@Composable
fun VentasScreen(
    onVer: (String) -> Unit,
    onNueva: () -> Unit,
) {
    val vm: VentasViewModel = appViewModel { VentasViewModel(it.ventaRepository) }
    val state by vm.state.collectAsState()

    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(
        title = "Ventas",
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNueva,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Venta de mostrador") },
            )
        },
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
                FilterChip(
                    selected = state.estado == null,
                    onClick = { vm.setEstado(null) },
                    label = { Text("Todas") },
                )
                EstadosVenta.TODOS.forEach { estado ->
                    FilterChip(
                        selected = state.estado == estado,
                        onClick = { vm.setEstado(estado) },
                        label = { Text(estado) },
                    )
                }
            }

            ListState(
                loading = state.loading,
                error = state.error,
                isEmpty = state.items.isEmpty(),
                onRetry = vm::load,
                emptyTitle = "Sin ventas",
                emptyMessage = "Genera una venta desde una orden entregada o en mostrador.",
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.items, key = { it.id }) { venta ->
                        VentaCard(venta = venta, onClick = { onVer(venta.id) })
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
private fun VentaCard(venta: VentaDto, onClick: () -> Unit) {
    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = venta.folio,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                EstadoVentaChip(venta.estado)
            }
            Text(
                text = "${formatFecha(venta.fecha)} · ${formatMoney(venta.total)}",
                style = MaterialTheme.typography.bodyMedium,
            )
            venta.metodoPago?.let {
                Text(
                    text = "Pagada con $it",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun EstadoVentaChip(estado: String, modifier: Modifier = Modifier) {
    val brand = LocalBrandColors.current
    val (bg, fg) = when (estado) {
        EstadosVenta.PENDIENTE -> brand.warningContainer to brand.onWarningContainer
        EstadosVenta.PAGADA -> brand.successContainer to brand.onSuccessContainer
        EstadosVenta.CANCELADA -> MaterialTheme.colorScheme.errorContainer to
            MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant to
            MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(color = bg, contentColor = fg, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            text = estado,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun VentaDetalleScreen(
    ventaId: String,
    onBack: () -> Unit,
) {
    val vm: VentaDetalleViewModel = appViewModel { VentaDetalleViewModel(it.ventaRepository) }
    val state by vm.state.collectAsState()
    var showPago by remember { mutableStateOf(false) }
    var showCancelar by remember { mutableStateOf(false) }

    LaunchedEffect(ventaId) { vm.load(ventaId) }

    ScreenScaffold(
        title = state.venta?.folio ?: "Venta",
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::refresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        val venta = state.venta
        when {
            state.loading && venta == null -> LoadingState(Modifier.padding(padding))
            venta == null -> ErrorState(
                message = state.error ?: "No se pudo cargar la venta.",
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

                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = venta.folio,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        EstadoVentaChip(venta.estado)
                    }
                    InfoRow("Fecha", formatFecha(venta.fecha))
                    InfoRow("Método de pago", venta.metodoPago)
                    InfoRow("Referencia", venta.referenciaPago)
                    venta.pagadaEn?.let { InfoRow("Pagada", formatFecha(it)) }
                    venta.canceladaEn?.let { InfoRow("Cancelada", formatFecha(it)) }
                    venta.motivoCancelacion?.let { InfoRow("Motivo", it) }
                }

                SectionCard(title = "Conceptos (${venta.lineas.size})") {
                    venta.lineas.forEach { linea ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(linea.descripcion, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "${linea.tipo} · ${formatCantidad(linea.cantidad)} × ${formatMoney(linea.precioUnitario)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(formatMoney(linea.subtotal), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                SectionCard(title = "Totales") {
                    InfoRow("Subtotal", formatMoney(venta.subtotal))
                    InfoRow("Descuento", formatMoney(venta.descuento))
                    InfoRow("Impuestos", formatMoney(venta.impuestos))
                    InfoRow("Total", formatMoney(venta.total))
                }

                if (venta.estado == EstadosVenta.PENDIENTE) {
                    Button(
                        onClick = { showPago = true },
                        enabled = !state.saving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Registrar pago de ${formatMoney(venta.total)}")
                    }
                    OutlinedButton(
                        onClick = { showCancelar = true },
                        enabled = !state.saving,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Cancelar venta")
                    }
                }
            }
        }
    }

    if (showPago) {
        PagoDialog(
            total = state.venta?.total ?: 0.0,
            onConfirm = { metodo, referencia ->
                vm.registrarPago(metodo, referencia)
                showPago = false
            },
            onDismiss = { showPago = false },
        )
    }
    if (showCancelar) {
        CancelarVentaDialog(
            onConfirm = { motivo ->
                vm.cancelar(motivo)
                showCancelar = false
            },
            onDismiss = { showCancelar = false },
        )
    }
}

@Composable
private fun PagoDialog(
    total: Double,
    onConfirm: (metodo: String, referencia: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var metodo by remember { mutableStateOf(MetodosPago.TODOS.first()) }
    var referencia by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Registrar pago") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Total a cobrar: ${formatMoney(total)}", style = MaterialTheme.typography.bodyMedium)
                MetodosPago.TODOS.forEach { opcion ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = metodo == opcion, onClick = { metodo = opcion }),
                    ) {
                        RadioButton(selected = metodo == opcion, onClick = { metodo = opcion })
                        Text(opcion)
                    }
                }
                if (metodo != "Efectivo") {
                    OutlinedTextField(
                        value = referencia,
                        onValueChange = { if (it.length <= 100) referencia = it },
                        label = { Text("Referencia (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(metodo, referencia.takeIf { metodo != "Efectivo" })
            }) { Text("Cobrar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun CancelarVentaDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var motivo by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cancelar venta") },
        text = {
            OutlinedTextField(
                value = motivo,
                onValueChange = { if (it.length <= 255) motivo = it },
                label = { Text("Motivo") },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(motivo) }, enabled = motivo.isNotBlank()) {
                Text("Cancelar venta")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Volver") } },
    )
}
