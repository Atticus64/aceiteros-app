package com.example.aceiterosready.presentation.citas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.CitaDto
import com.example.aceiterosready.data.model.CreateCitaRequest
import com.example.aceiterosready.data.model.HorarioDto
import com.example.aceiterosready.data.model.ServicioDto
import com.example.aceiterosready.data.model.SlotDto
import com.example.aceiterosready.data.model.TallerDto
import com.example.aceiterosready.data.model.UserDto
import com.example.aceiterosready.data.model.VehiculoDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.CatalogRepository
import com.example.aceiterosready.data.repository.CitaRepository
import com.example.aceiterosready.data.repository.UsuarioRepository
import com.example.aceiterosready.presentation.common.Roles
import com.example.aceiterosready.presentation.common.hoyIso
import com.example.aceiterosready.presentation.common.sumarDias
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private fun <T> ApiResult<List<T>>.dataOrEmpty(): List<T> =
    (this as? ApiResult.Success<List<T>>)?.data.orEmpty()

/** Selector de día + horarios libres, compartido por "nueva cita" y "reprogramar". */
data class AgendaState(
    val fecha: String = hoyIso(),
    val cargando: Boolean = false,
    val slots: List<SlotDto> = emptyList(),
    val slotSeleccionado: SlotDto? = null,
    val error: String? = null,
)

private suspend fun cargarAgenda(
    citaRepository: CitaRepository,
    agenda: AgendaState,
    tallerId: String,
    servicioId: String?,
): AgendaState = when (
    val result = citaRepository.disponibilidad(tallerId, agenda.fecha, servicioId)
) {
    is ApiResult.Success -> agenda.copy(cargando = false, slots = result.data.slots, error = null)
    else -> agenda.copy(cargando = false, slots = emptyList(), error = result.userMessage())
}

// ---------- Listado ----------

data class CitasState(
    val loading: Boolean = true,
    val citas: List<CitaDto> = emptyList(),
    val estado: String? = null,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
)

class CitasViewModel(
    private val citaRepository: CitaRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(CitasState())
    val state: StateFlow<CitasState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = citaRepository.listCitas(estado = _state.value.estado)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loading = false,
                        citas = result.data.items,
                        page = result.data.meta?.page ?: 1,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update { it.copy(loading = false, error = result.userMessage()) }
            }
        }
    }

    fun onEstadoChange(estado: String?) {
        _state.update { it.copy(estado = estado, citas = emptyList()) }
        load()
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasMore || current.loadingMore) return
        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            when (val result = citaRepository.listCitas(estado = current.estado, page = current.page + 1)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        citas = it.citas + result.data.items,
                        page = result.data.meta?.page ?: it.page,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update { it.copy(loadingMore = false, error = result.userMessage()) }
            }
        }
    }
}

// ---------- Nueva cita ----------

data class CitaFormState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val vehiculos: List<VehiculoDto> = emptyList(),
    val servicios: List<ServicioDto> = emptyList(),
    val talleres: List<TallerDto> = emptyList(),
    val vehiculoId: String? = null,
    val servicioId: String? = null,
    val tallerId: String? = null,
    val agenda: AgendaState = AgendaState(),
    val error: String? = null,
    val creadaId: String? = null,
)

class CitaFormViewModel(
    private val citaRepository: CitaRepository,
    private val catalogRepository: CatalogRepository,
    private val user: UserDto,
) : ViewModel() {

    private val _state = MutableStateFlow(CitaFormState(tallerId = user.tallerId))
    val state: StateFlow<CitaFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val vehiculos = catalogRepository.listVehiculos()
            val servicios = catalogRepository.listServicios(activo = true)
            // Sin taller fijo (cliente sin vínculo o administrador) se elige uno.
            val talleres = if (user.tallerId == null) {
                catalogRepository.listTalleres(activo = true)
            } else {
                ApiResult.Success(emptyList())
            }
            _state.update {
                it.copy(
                    loading = false,
                    vehiculos = vehiculos.dataOrEmpty(),
                    servicios = servicios.dataOrEmpty(),
                    talleres = talleres.dataOrEmpty(),
                    error = listOf(vehiculos, servicios, talleres)
                        .firstOrNull { r -> r !is ApiResult.Success<*> }
                        ?.userMessage(),
                )
            }
            recargarAgenda()
        }
    }

    fun setVehiculo(id: String) = _state.update { it.copy(vehiculoId = id) }

    fun setServicio(id: String?) {
        _state.update { it.copy(servicioId = id) }
        recargarAgenda()
    }

    fun setTaller(id: String) {
        _state.update { it.copy(tallerId = id) }
        recargarAgenda()
    }

    fun moverDia(dias: Int) {
        val nueva = sumarDias(_state.value.agenda.fecha, dias)
        if (dias < 0 && nueva < hoyIso()) return
        _state.update { it.copy(agenda = it.agenda.copy(fecha = nueva)) }
        recargarAgenda()
    }

    fun seleccionarSlot(slot: SlotDto) =
        _state.update { it.copy(agenda = it.agenda.copy(slotSeleccionado = slot)) }

    private fun recargarAgenda() {
        val tallerId = _state.value.tallerId ?: return
        _state.update {
            it.copy(agenda = it.agenda.copy(cargando = true, slotSeleccionado = null))
        }
        viewModelScope.launch {
            val agenda = cargarAgenda(
                citaRepository,
                _state.value.agenda,
                tallerId,
                _state.value.servicioId,
            )
            _state.update { it.copy(agenda = agenda) }
        }
    }

    fun save() {
        val current = _state.value
        val vehiculo = current.vehiculos.firstOrNull { it.id == current.vehiculoId }
        val slot = current.agenda.slotSeleccionado
        val error = when {
            vehiculo == null -> "Selecciona un vehículo."
            current.tallerId == null -> "Selecciona un taller."
            slot == null -> "Selecciona un horario disponible."
            user.rol != Roles.CLIENTE && vehiculo.clienteId == null ->
                "El vehículo no tiene un cliente asignado."
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null) }
            val result = citaRepository.createCita(
                CreateCitaRequest(
                    vehiculoId = vehiculo!!.id,
                    fechaInicio = slot!!.inicio,
                    tallerId = current.tallerId,
                    // El backend toma el cliente de la sesión cuando quien agenda es el cliente.
                    clienteId = if (user.rol == Roles.CLIENTE) null else vehiculo.clienteId,
                    servicioId = current.servicioId,
                    servicioSolicitado = if (current.servicioId == null) "Revisión general" else null,
                ),
            )
            when (result) {
                is ApiResult.Success -> _state.update { it.copy(saving = false, creadaId = result.data.id) }
                else -> _state.update { it.copy(saving = false, error = result.userMessage()) }
            }
        }
    }
}

// ---------- Detalle ----------

data class CitaDetalleState(
    val loading: Boolean = true,
    val cita: CitaDto? = null,
    val vehiculo: VehiculoDto? = null,
    val mecanicos: List<UserDto> = emptyList(),
    val saving: Boolean = false,
    val reprogramando: Boolean = false,
    val agenda: AgendaState = AgendaState(),
    val error: String? = null,
    val message: String? = null,
    /** Orden creada por el check-in; la pantalla navega a ella. */
    val ordenCreadaId: String? = null,
)

class CitaDetalleViewModel(
    private val citaRepository: CitaRepository,
    private val catalogRepository: CatalogRepository,
    private val usuarioRepository: UsuarioRepository,
    private val user: UserDto,
) : ViewModel() {

    private val _state = MutableStateFlow(CitaDetalleState())
    val state: StateFlow<CitaDetalleState> = _state.asStateFlow()

    private var citaId: String? = null
    private val esPersonal get() = user.rol == Roles.ADMINISTRADOR || user.rol == Roles.RECEPCIONISTA

    fun load(id: String) {
        citaId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = citaRepository.getCita(id)) {
                is ApiResult.Success -> {
                    _state.update { it.copy(cita = result.data) }
                    when (val vehiculo = catalogRepository.getVehiculo(result.data.vehiculoId)) {
                        is ApiResult.Success -> _state.update { it.copy(vehiculo = vehiculo.data) }
                        else -> Unit
                    }
                }
                else -> _state.update { it.copy(error = result.userMessage()) }
            }
            if (esPersonal && _state.value.mecanicos.isEmpty()) {
                _state.update { it.copy(mecanicos = usuarioRepository.listMecanicos().dataOrEmpty()) }
            }
            _state.update { it.copy(loading = false) }
        }
    }

    fun refresh() {
        citaId?.let(::load)
    }

    private fun accion(
        exito: String,
        call: suspend (String) -> ApiResult<CitaDto>,
    ) {
        val id = citaId ?: return
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, message = null) }
            when (val result = call(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(saving = false, cita = result.data, message = exito, reprogramando = false)
                }
                else -> _state.update { it.copy(saving = false, error = result.userMessage()) }
            }
        }
    }

    fun confirmar(mecanicoId: String?) =
        accion("Cita confirmada.") { citaRepository.confirmar(it, mecanicoId) }

    fun cancelar(motivo: String?) =
        accion("Cita cancelada.") { citaRepository.cancelar(it, motivo?.trim()?.ifBlank { null }) }

    fun checkIn(kilometraje: Int) {
        val id = citaId ?: return
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, message = null) }
            when (val result = citaRepository.checkIn(id, kilometraje)) {
                is ApiResult.Success -> _state.update {
                    it.copy(saving = false, cita = result.data.cita, ordenCreadaId = result.data.orden.id)
                }
                else -> _state.update { it.copy(saving = false, error = result.userMessage()) }
            }
        }
    }

    fun ordenAbierta() = _state.update { it.copy(ordenCreadaId = null) }

    fun iniciarReprogramacion() {
        _state.update { it.copy(reprogramando = true, agenda = AgendaState()) }
        recargarAgenda()
    }

    fun cerrarReprogramacion() = _state.update { it.copy(reprogramando = false) }

    fun moverDia(dias: Int) {
        val nueva = sumarDias(_state.value.agenda.fecha, dias)
        if (dias < 0 && nueva < hoyIso()) return
        _state.update { it.copy(agenda = it.agenda.copy(fecha = nueva)) }
        recargarAgenda()
    }

    fun seleccionarSlot(slot: SlotDto) =
        _state.update { it.copy(agenda = it.agenda.copy(slotSeleccionado = slot)) }

    private fun recargarAgenda() {
        val cita = _state.value.cita ?: return
        _state.update { it.copy(agenda = it.agenda.copy(cargando = true, slotSeleccionado = null)) }
        viewModelScope.launch {
            val agenda = cargarAgenda(citaRepository, _state.value.agenda, cita.tallerId, cita.servicioId)
            _state.update { it.copy(agenda = agenda) }
        }
    }

    fun reprogramar() {
        val slot = _state.value.agenda.slotSeleccionado ?: return
        accion("Cita reprogramada.") { citaRepository.reprogramar(it, slot.inicio) }
    }
}

// ---------- Horarios del taller ----------

data class DiaHorario(
    val diaSemana: Int,
    val abierto: Boolean = false,
    val apertura: String = "08:00",
    val cierre: String = "18:00",
)

data class HorariosState(
    val loading: Boolean = true,
    val saving: Boolean = false,
    val talleres: List<TallerDto> = emptyList(),
    val tallerId: String? = null,
    val dias: List<DiaHorario> = (0..6).map { DiaHorario(it) },
    val error: String? = null,
    val message: String? = null,
)

class HorariosTallerViewModel(
    private val citaRepository: CitaRepository,
    private val catalogRepository: CatalogRepository,
    user: UserDto,
) : ViewModel() {

    private val _state = MutableStateFlow(HorariosState(tallerId = user.tallerId))
    val state: StateFlow<HorariosState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val talleres = catalogRepository.listTalleres().dataOrEmpty()
            _state.update {
                it.copy(talleres = talleres, tallerId = it.tallerId ?: talleres.firstOrNull()?.id)
            }
            cargar()
        }
    }

    fun setTaller(id: String) {
        _state.update { it.copy(tallerId = id) }
        viewModelScope.launch { cargar() }
    }

    private suspend fun cargar() {
        val tallerId = _state.value.tallerId
        if (tallerId == null) {
            _state.update { it.copy(loading = false, error = "No hay talleres disponibles.") }
            return
        }
        _state.update { it.copy(loading = true, error = null, message = null) }
        when (val result = citaRepository.getHorarios(tallerId)) {
            is ApiResult.Success -> _state.update { it.copy(loading = false, dias = aDias(result.data)) }
            else -> _state.update { it.copy(loading = false, error = result.userMessage()) }
        }
    }

    fun update(dia: Int, block: (DiaHorario) -> DiaHorario) = _state.update { state ->
        state.copy(dias = state.dias.map { if (it.diaSemana == dia) block(it) else it })
    }

    fun save() {
        val tallerId = _state.value.tallerId ?: return
        val abiertos = _state.value.dias.filter { it.abierto }
        val invalido = abiertos.firstOrNull {
            !HHMM.matches(it.apertura) || !HHMM.matches(it.cierre) || it.apertura >= it.cierre
        }
        if (invalido != null) {
            _state.update {
                it.copy(error = "Revisa el horario del ${DIAS[invalido.diaSemana]}: usa HH:mm y apertura antes del cierre.")
            }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(saving = true, error = null, message = null) }
            val horarios = abiertos.map { HorarioDto(it.diaSemana, it.apertura, it.cierre) }
            when (val result = citaRepository.replaceHorarios(tallerId, horarios)) {
                is ApiResult.Success -> _state.update {
                    it.copy(saving = false, dias = aDias(result.data), message = "Horario guardado.")
                }
                else -> _state.update { it.copy(saving = false, error = result.userMessage()) }
            }
        }
    }

    private fun aDias(horarios: List<HorarioDto>): List<DiaHorario> = (0..6).map { dia ->
        horarios.firstOrNull { it.diaSemana == dia }
            ?.let { DiaHorario(dia, abierto = true, apertura = it.apertura, cierre = it.cierre) }
            ?: DiaHorario(dia)
    }

    companion object {
        val DIAS = listOf("Domingo", "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")
        private val HHMM = Regex("""([01]\d|2[0-3]):[0-5]\d""")
    }
}
