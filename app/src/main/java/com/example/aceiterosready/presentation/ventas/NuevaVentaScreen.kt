package com.example.aceiterosready.presentation.ventas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.aceiterosready.data.model.ClienteDto
import com.example.aceiterosready.data.model.RefaccionDto
import com.example.aceiterosready.data.model.UserDto
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.presentation.common.InfoRow
import com.example.aceiterosready.presentation.common.InlineMessage
import com.example.aceiterosready.presentation.common.LoadingState
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.SectionCard
import com.example.aceiterosready.presentation.common.SelectorField
import com.example.aceiterosready.presentation.common.esAdmin
import com.example.aceiterosready.presentation.common.formatMoney
import com.example.aceiterosready.presentation.common.nombreCompleto

/** Venta de mostrador: refacciones del inventario y productos libres, sin orden. */
@Composable
fun NuevaVentaScreen(
    user: UserDto,
    onBack: () -> Unit,
    onCreated: (String) -> Unit,
) {
    val vm: NuevaVentaViewModel = appViewModel {
        NuevaVentaViewModel(
            it.ventaRepository,
            it.catalogRepository,
            it.usuarioRepository,
            esAdmin = user.esAdmin(),
        )
    }
    val state by vm.state.collectAsState()
    var showRefaccion by remember { mutableStateOf(false) }
    var showProducto by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.load() }

    ScreenScaffold(title = "Venta de mostrador", onBack = onBack) { padding ->
        if (state.loading) {
            LoadingState(Modifier.padding(padding))
            return@ScreenScaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            InlineMessage(state.error, isError = true)

            SectionCard(title = "Datos") {
                if (state.esAdmin) {
                    SelectorField(
                        label = "Taller",
                        options = state.talleres,
                        selected = state.talleres.firstOrNull { it.id == state.tallerId },
                        optionLabel = { it.nombre },
                        onSelect = vm::selectTaller,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val publico = ClienteDto(id = "", nombre = "Público en general")
                SelectorField(
                    label = "Cliente (opcional)",
                    options = listOf(publico) + state.clientes,
                    selected = state.cliente ?: publico,
                    optionLabel = { it.nombreCompleto() },
                    onSelect = { vm.selectCliente(it.takeIf { c -> c.id.isNotEmpty() }) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SectionCard(title = "Conceptos (${state.lineas.size})") {
                if (state.lineas.isEmpty()) {
                    Text(
                        "Agrega refacciones del inventario o productos libres.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                state.lineas.forEach { linea ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(linea.descripcion, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "${if (linea is LineaBorrador.Refaccion) "Refacción" else "Producto"} · " +
                                    "${linea.cantidad} × ${formatMoney(linea.precioUnitario)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(formatMoney(linea.subtotal), style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = { vm.quitarLinea(linea.key) }) {
                            Icon(Icons.Filled.Close, contentDescription = "Quitar")
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showRefaccion = true },
                        enabled = !state.esAdmin || state.tallerId != null,
                        modifier = Modifier.weight(1f),
                    ) { Text("+ Refacción") }
                    OutlinedButton(
                        onClick = { showProducto = true },
                        modifier = Modifier.weight(1f),
                    ) { Text("+ Producto") }
                }
            }

            SectionCard(title = "Totales") {
                OutlinedTextField(
                    value = state.descuentoText,
                    onValueChange = vm::onDescuentoChange,
                    label = { Text("Descuento ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.conIva, onCheckedChange = vm::onIvaChange)
                    Text("Agregar IVA 16 %", style = MaterialTheme.typography.bodyMedium)
                }
                InfoRow("Subtotal", formatMoney(state.subtotal))
                InfoRow("Descuento", formatMoney(state.descuento))
                InfoRow("Impuestos", formatMoney(state.impuestos))
                Text(
                    text = "Total ${formatMoney(state.total)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "El backend recalcula con el precio vigente de cada refacción.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            SectionCard(title = "Pago") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = state.cobrarAhora, onCheckedChange = vm::onCobrarAhoraChange)
                    Text("Cobrar ahora", style = MaterialTheme.typography.bodyMedium)
                }
                if (state.cobrarAhora) {
                    MetodosPago.TODOS.forEach { metodo ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = state.metodoPago == metodo,
                                    onClick = { vm.onMetodoPagoChange(metodo) },
                                ),
                        ) {
                            RadioButton(
                                selected = state.metodoPago == metodo,
                                onClick = { vm.onMetodoPagoChange(metodo) },
                            )
                            Text(metodo)
                        }
                    }
                    if (state.metodoPago != "Efectivo") {
                        OutlinedTextField(
                            value = state.referencia,
                            onValueChange = vm::onReferenciaChange,
                            label = { Text("Referencia (opcional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    Text(
                        "La venta quedará Pendiente y podrás cobrarla desde Ventas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = { vm.guardar(onCreated) },
                enabled = !state.saving && state.lineas.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    when {
                        state.saving -> "Guardando…"
                        state.cobrarAhora -> "Cobrar ${formatMoney(state.total)}"
                        else -> "Guardar venta pendiente"
                    },
                )
            }
        }
    }

    if (showRefaccion) {
        AgregarRefaccionDialog(
            refacciones = state.refacciones,
            disponible = { it.stock - state.enCarrito(it.id) },
            onAgregar = vm::agregarRefaccion,
            onDismiss = { showRefaccion = false },
        )
    }
    if (showProducto) {
        AgregarProductoDialog(
            onAgregar = vm::agregarProducto,
            onDismiss = { showProducto = false },
        )
    }
}

@Composable
private fun AgregarRefaccionDialog(
    refacciones: List<RefaccionDto>,
    disponible: (RefaccionDto) -> Int,
    onAgregar: (RefaccionDto, Int) -> String?,
    onDismiss: () -> Unit,
) {
    var refaccion by remember { mutableStateOf<RefaccionDto?>(null) }
    var cantidad by remember { mutableStateOf("1") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar refacción") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectorField(
                    label = "Refacción",
                    options = refacciones,
                    selected = refaccion,
                    optionLabel = {
                        "${it.codigo} · ${it.nombre} · ${formatMoney(it.precio)} · stock ${disponible(it)}"
                    },
                    onSelect = { refaccion = it; error = null },
                    enabled = refacciones.isNotEmpty(),
                    placeholder = if (refacciones.isEmpty()) "Sin refacciones" else "Selecciona una refacción",
                    modifier = Modifier.fillMaxWidth(),
                )
                CantidadField(cantidad) { cantidad = it; error = null }
                InlineMessage(error, isError = true)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val seleccion = refaccion
                    error = if (seleccion == null) {
                        "Selecciona una refacción."
                    } else {
                        onAgregar(seleccion, cantidad.toIntOrNull() ?: 0)
                    }
                    if (error == null) onDismiss()
                },
            ) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun AgregarProductoDialog(
    onAgregar: (String, Int, Double) -> String?,
    onDismiss: () -> Unit,
) {
    var descripcion by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("1") }
    var precio by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Agregar producto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { if (it.length <= 255) descripcion = it; error = null },
                    label = { Text("Descripción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                CantidadField(cantidad) { cantidad = it; error = null }
                OutlinedTextField(
                    value = precio,
                    onValueChange = {
                        if (it.isEmpty() || it.matches(Regex("""\d{0,7}(\.\d{0,2})?"""))) precio = it
                        error = null
                    },
                    label = { Text("Precio unitario ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                InlineMessage(error, isError = true)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val precioValor = precio.toDoubleOrNull()
                    error = if (precioValor == null) {
                        "Escribe el precio."
                    } else {
                        onAgregar(descripcion, cantidad.toIntOrNull() ?: 0, precioValor)
                    }
                    if (error == null) onDismiss()
                },
            ) { Text("Agregar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun CantidadField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { if (it.length <= 5 && it.all(Char::isDigit)) onChange(it) },
        label = { Text("Cantidad") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth(),
    )
}
