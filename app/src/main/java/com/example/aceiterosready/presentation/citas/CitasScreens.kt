package com.example.aceiterosready.presentation.citas

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import com.example.aceiterosready.presentation.common.AppCard
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.example.aceiterosready.data.model.CitaDto
import com.example.aceiterosready.data.model.SlotDto
import com.example.aceiterosready.data.model.UserDto
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.presentation.common.ErrorState
import com.example.aceiterosready.presentation.common.EstadosCita
import com.example.aceiterosready.presentation.common.InfoRow
import com.example.aceiterosready.presentation.common.InlineMessage
import com.example.aceiterosready.presentation.common.ListState
import com.example.aceiterosready.presentation.common.LoadingState
import com.example.aceiterosready.presentation.common.Roles
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.SectionCard
import com.example.aceiterosready.presentation.common.SelectorField
import com.example.aceiterosready.presentation.common.formatFecha
import com.example.aceiterosready.presentation.common.formatHora
import com.example.aceiterosready.presentation.common.nombreCompleto

private fun UserDto.esPersonalCitas() = rol == Roles.ADMINISTRADOR || rol == Roles.RECEPCIONISTA

@Composable
fun CitasScreen(
    onNueva: () -> Unit,
    onVer: (String) -> Unit,
) {
    val vm: CitasViewModel = appViewModel { CitasViewModel(it.citaRepository) }
    val state by vm.state.collectAsState()

    ScreenScaffold(
        title = "Citas",
        actions = {
            IconButton(onClick = vm::load) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNueva,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Agendar") },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.estado == null,
                    onClick = { vm.onEstadoChange(null) },
                    label = { Text("Todas") },
                )
                EstadosCita.TODOS.forEach { estado ->
                    FilterChip(
                        selected = state.estado == estado,
                        onClick = { vm.onEstadoChange(estado) },
                        label = { Text(EstadosCita.label(estado)) },
                    )
                }
            }
            ListState(
                loading = state.loading,
                error = state.error,
                isEmpty = state.citas.isEmpty(),
                onRetry = vm::load,
                emptyTitle = "Sin citas",
                emptyMessage = "Agenda una cita para tu siguiente servicio.",
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.citas, key = { it.id }) { cita ->
                        CitaCard(cita = cita, onClick = { onVer(cita.id) })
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
fun CitaCard(cita: CitaDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatFecha(cita.fechaInicio),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = EstadosCita.label(cita.estado),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Text(cita.servicioSolicitado, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Selector de día con flechas y los horarios libres de ese día. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AgendaPicker(
    agenda: AgendaState,
    onMoverDia: (Int) -> Unit,
    onSeleccionar: (SlotDto) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onMoverDia(-1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Día anterior")
            }
            Text(
                text = agenda.fecha,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = { onMoverDia(1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Día siguiente")
            }
        }
        when {
            agenda.cargando -> CircularProgressIndicator()
            agenda.error != null -> InlineMessage(agenda.error, isError = true)
            agenda.slots.isEmpty() -> Text(
                "No hay horarios disponibles este día.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            // shortcut: las horas se muestran en la zona del dispositivo, no en la del taller; usar DisponibilidadDto.timezone si atienden clientes de otra zona.
            else -> FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                agenda.slots.forEach { slot ->
                    FilterChip(
                        selected = agenda.slotSeleccionado == slot,
                        onClick = { onSeleccionar(slot) },
                        label = { Text(formatHora(slot.inicio)) },
                    )
                }
            }
        }
    }
}

@Composable
fun CitaFormScreen(
    user: UserDto,
    onBack: () -> Unit,
    onCreada: (String) -> Unit,
) {
    val vm: CitaFormViewModel = appViewModel {
        CitaFormViewModel(it.citaRepository, it.catalogRepository, user)
    }
    val state by vm.state.collectAsState()

    LaunchedEffect(state.creadaId) { state.creadaId?.let(onCreada) }

    ScreenScaffold(title = "Agendar cita", onBack = onBack) { padding ->
        if (state.loading) {
            LoadingState(Modifier.padding(padding))
            return@ScreenScaffold
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InlineMessage(state.error, isError = true)

            if (user.tallerId == null) {
                SelectorField(
                    label = "Taller",
                    options = state.talleres,
                    selected = state.talleres.firstOrNull { it.id == state.tallerId },
                    optionLabel = { it.nombre },
                    onSelect = { vm.setTaller(it.id) },
                )
            }
            SelectorField(
                label = "Vehículo",
                options = state.vehiculos,
                selected = state.vehiculos.firstOrNull { it.id == state.vehiculoId },
                optionLabel = { "${it.marca} ${it.modelo} · ${it.placa}" },
                onSelect = { vm.setVehiculo(it.id) },
            )
            SelectorField(
                label = "Servicio (opcional)",
                options = state.servicios,
                selected = state.servicios.firstOrNull { it.id == state.servicioId },
                optionLabel = { "${it.nombre} · ${it.duracionMin} min" },
                onSelect = { vm.setServicio(it.id) },
                placeholder = "Revisión general",
            )

            Text("Horario", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (state.tallerId == null) {
                Text("Selecciona un taller para ver los horarios.")
            } else {
                AgendaPicker(state.agenda, vm::moverDia, vm::seleccionarSlot)
            }

            Button(
                onClick = vm::save,
                enabled = !state.saving && state.agenda.slotSeleccionado != null,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (state.saving) "Agendando…" else "Agendar cita")
            }
        }
    }
}

@Composable
fun CitaDetalleScreen(
    citaId: String,
    user: UserDto,
    onBack: () -> Unit,
    onVerOrden: (String) -> Unit,
) {
    val vm: CitaDetalleViewModel = appViewModel {
        CitaDetalleViewModel(it.citaRepository, it.catalogRepository, it.usuarioRepository, user)
    }
    val state by vm.state.collectAsState()
    var showConfirmar by remember { mutableStateOf(false) }
    var showCancelar by remember { mutableStateOf(false) }
    var showCheckIn by remember { mutableStateOf(false) }

    LaunchedEffect(citaId) { vm.load(citaId) }
    LaunchedEffect(state.ordenCreadaId) {
        state.ordenCreadaId?.let {
            vm.ordenAbierta()
            onVerOrden(it)
        }
    }

    ScreenScaffold(
        title = "Cita",
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::refresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        val cita = state.cita
        when {
            state.loading && cita == null -> LoadingState(Modifier.padding(padding))
            cita == null -> ErrorState(
                message = state.error ?: "No se pudo cargar la cita.",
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
                InlineMessage(state.message)
                InlineMessage(state.error, isError = true)

                val activa = cita.estado in EstadosCita.ACTIVOS
                val personal = user.esPersonalCitas()

                SectionCard(title = cita.servicioSolicitado) {
                    InfoRow("Estado", EstadosCita.label(cita.estado))
                    InfoRow("Inicio", formatFecha(cita.fechaInicio))
                    InfoRow("Fin", formatFecha(cita.fechaFin))
                    InfoRow("Vehículo", state.vehiculo?.let { "${it.marca} ${it.modelo} · ${it.placa}" })
                    if (personal) {
                        InfoRow("Mecánico", state.mecanicos.firstOrNull { it.id == cita.mecanicoId }?.nombreCompleto())
                    }
                    InfoRow("Cancelación", cita.motivoCancelacion)
                }

                if (cita.ordenId != null) {
                    OutlinedButton(
                        onClick = { onVerOrden(cita.ordenId) },
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Ver orden generada") }
                }

                if (activa && personal) {
                    if (cita.estado == EstadosCita.PENDIENTE) {
                        Button(
                            onClick = { showConfirmar = true },
                            enabled = !state.saving,
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Confirmar") }
                    }
                    Button(
                        onClick = { showCheckIn = true },
                        enabled = !state.saving,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Check-in (crear orden)") }
                    OutlinedButton(
                        onClick = vm::iniciarReprogramacion,
                        enabled = !state.saving,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Reprogramar") }
                }

                if (state.reprogramando) {
                    SectionCard(title = "Nuevo horario") {
                        AgendaPicker(state.agenda, vm::moverDia, vm::seleccionarSlot)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = vm::cerrarReprogramacion) { Text("Cerrar") }
                            Button(
                                onClick = vm::reprogramar,
                                enabled = !state.saving && state.agenda.slotSeleccionado != null,
                            ) { Text("Guardar horario") }
                        }
                    }
                }

                if (activa) {
                    TextButton(
                        onClick = { showCancelar = true },
                        enabled = !state.saving,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Cancelar cita", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }

    if (showConfirmar) {
        var mecanicoId by remember { mutableStateOf(state.cita?.mecanicoId) }
        AlertDialog(
            onDismissRequest = { showConfirmar = false },
            title = { Text("Confirmar cita") },
            text = {
                SelectorField(
                    label = "Mecánico (opcional)",
                    options = state.mecanicos,
                    selected = state.mecanicos.firstOrNull { it.id == mecanicoId },
                    optionLabel = { it.nombreCompleto() },
                    onSelect = { mecanicoId = it.id },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmar = false
                    vm.confirmar(mecanicoId)
                }) { Text("Confirmar") }
            },
            dismissButton = { TextButton(onClick = { showConfirmar = false }) { Text("Volver") } },
        )
    }

    if (showCancelar) {
        var motivo by remember { mutableStateOf("") }
        val motivoValido = motivo.isBlank() || motivo.trim().length >= 3
        AlertDialog(
            onDismissRequest = { showCancelar = false },
            title = { Text("Cancelar cita") },
            text = {
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it.take(500) },
                    label = { Text("Motivo (opcional)") },
                    isError = !motivoValido,
                    supportingText = { if (!motivoValido) Text("Mínimo 3 caracteres.") },
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelar = false
                        vm.cancelar(motivo)
                    },
                    enabled = motivoValido,
                ) { Text("Cancelar cita") }
            },
            dismissButton = { TextButton(onClick = { showCancelar = false }) { Text("Volver") } },
        )
    }

    if (showCheckIn) {
        var km by remember { mutableStateOf(state.vehiculo?.kilometraje?.toString().orEmpty()) }
        val kmValido = km.toIntOrNull()?.let { it in 0..9_999_999 } == true
        AlertDialog(
            onDismissRequest = { showCheckIn = false },
            title = { Text("Check-in") },
            text = {
                OutlinedTextField(
                    value = km,
                    onValueChange = { km = it.filter(Char::isDigit) },
                    label = { Text("Kilometraje de ingreso") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCheckIn = false
                        vm.checkIn(km.toInt())
                    },
                    enabled = kmValido,
                ) { Text("Crear orden") }
            },
            dismissButton = { TextButton(onClick = { showCheckIn = false }) { Text("Volver") } },
        )
    }
}

@Composable
fun HorariosTallerScreen(
    user: UserDto,
    onBack: (() -> Unit)? = null,
) {
    val vm: HorariosTallerViewModel = appViewModel {
        HorariosTallerViewModel(it.citaRepository, it.catalogRepository, user)
    }
    val state by vm.state.collectAsState()

    ScreenScaffold(title = "Horarios del taller", onBack = onBack) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            InlineMessage(state.message)
            InlineMessage(state.error, isError = true)

            if (state.talleres.size > 1) {
                SelectorField(
                    label = "Taller",
                    options = state.talleres,
                    selected = state.talleres.firstOrNull { it.id == state.tallerId },
                    optionLabel = { it.nombre },
                    onSelect = { vm.setTaller(it.id) },
                )
            }

            if (state.loading) {
                CircularProgressIndicator()
                return@Column
            }

            state.dias.forEach { dia ->
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(HorariosTallerViewModel.DIAS[dia.diaSemana], fontWeight = FontWeight.SemiBold)
                            Text(
                                if (dia.abierto) "Abierto" else "Cerrado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (dia.abierto) {
                            OutlinedTextField(
                                value = dia.apertura,
                                onValueChange = { v -> vm.update(dia.diaSemana) { it.copy(apertura = v.take(5)) } },
                                label = { Text("Abre") },
                                singleLine = true,
                                modifier = Modifier.width(88.dp),
                            )
                            OutlinedTextField(
                                value = dia.cierre,
                                onValueChange = { v -> vm.update(dia.diaSemana) { it.copy(cierre = v.take(5)) } },
                                label = { Text("Cierra") },
                                singleLine = true,
                                modifier = Modifier.width(88.dp),
                            )
                        }
                        Switch(
                            checked = dia.abierto,
                            onCheckedChange = { checked -> vm.update(dia.diaSemana) { it.copy(abierto = checked) } },
                        )
                    }
                }
            }

            Button(
                onClick = vm::save,
                enabled = !state.saving && state.tallerId != null,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (state.saving) "Guardando…" else "Guardar horario") }
        }
    }
}
