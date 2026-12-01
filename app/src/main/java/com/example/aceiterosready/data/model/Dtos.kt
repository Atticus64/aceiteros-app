package com.example.aceiterosready.data.model

// ---------- Autenticación ----------

data class LoginRequest(
    val email: String,
    val password: String,
)

data class RegisterRequest(
    val nombre: String,
    val apellido: String? = null,
    val email: String,
    val password: String,
    val telefono: String? = null,
)

data class RefreshTokenRequest(
    val refreshToken: String,
)

data class UpdateProfileRequest(
    val nombre: String? = null,
    val apellido: String? = null,
    val telefono: String? = null,
)

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String,
)

data class UserDto(
    val id: String,
    val nombre: String,
    val apellido: String? = null,
    val email: String,
    val telefono: String? = null,
    val rolId: String,
    val rol: String,
    val tallerId: String? = null,
    val activo: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class TokensDto(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresIn: Int,
    val refreshExpiresIn: Int,
)

data class LoginData(
    val user: UserDto,
    val tokens: TokensDto,
)

data class RolDto(
    val id: String,
    val nombre: String,
    val descripcion: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

// ---------- Catálogos ----------

data class TallerDto(
    val id: String,
    val nombre: String,
    val direccion: String? = null,
    val telefono: String? = null,
    val timezone: String? = null,
    val activo: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class ServicioDto(
    val id: String,
    val nombre: String,
    val descripcion: String? = null,
    val categoria: String,
    val precio: Double,
    val duracionMin: Int,
    val intervaloKm: Int? = null,
    val intervaloMeses: Int? = null,
    val activo: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class RefaccionDto(
    val id: String,
    val codigo: String,
    val nombre: String,
    val descripcion: String? = null,
    val marca: String? = null,
    val tipo: String = "Refaccion",
    val stock: Int = 0,
    val stockMinimo: Int = 0,
    val precio: Double,
    val tallerId: String,
    val activo: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class MovimientoInventarioDto(
    val id: String,
    val refaccionId: String,
    val tallerId: String,
    val tipo: String,
    val cantidad: Int,
    val stockAnterior: Int,
    val stockNuevo: Int,
    val motivo: String,
    val ordenId: String? = null,
    val detalleOrdenId: String? = null,
    val usuarioId: String? = null,
    val createdAt: String,
)

data class VehiculoDto(
    val id: String,
    val placa: String,
    val vin: String? = null,
    val marca: String,
    val modelo: String,
    val anio: Int,
    val color: String? = null,
    val kilometraje: Int = 0,
    val clienteId: String? = null,
    val tallerId: String,
    val activo: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

/**
 * Resumen de cliente que devuelve el backend en listados y en órdenes.
 * No incluye email ni estado; para eso se usa [UserDto] desde /usuarios.
 */
data class ClienteDto(
    val id: String,
    val nombre: String,
    val apellido: String? = null,
    val telefono: String? = null,
)

data class MecanicoDto(
    val id: String,
    val nombre: String,
    val apellido: String? = null,
    val email: String,
    val telefono: String? = null,
    val tallerId: String? = null,
    val activo: Boolean = true,
)

// ---------- Órdenes ----------

data class VehiculoResumenDto(
    val id: String,
    val placa: String,
    val marca: String,
    val modelo: String,
    val anio: Int,
    val color: String? = null,
)

data class TallerResumenDto(
    val id: String,
    val nombre: String,
    val direccion: String? = null,
    val telefono: String? = null,
)

data class UsuarioResumenDto(
    val id: String,
    val nombre: String,
    val apellido: String? = null,
)

data class ServicioResumenDto(
    val id: String,
    val nombre: String,
    val categoria: String,
    val precio: Double,
    val duracionMin: Int,
)

data class RefaccionResumenDto(
    val id: String,
    val codigo: String,
    val nombre: String,
    val marca: String? = null,
    val precio: Double,
)

data class OrdenDto(
    val id: String,
    val folio: String,
    val estado: String,
    val vehiculo: VehiculoResumenDto? = null,
    val taller: TallerResumenDto? = null,
    val mecanico: UsuarioResumenDto? = null,
    val cliente: ClienteDto? = null,
    val fechaRecepcion: String,
    val fechaEntrega: String? = null,
    val fechaEstimadaEntrega: String? = null,
    val kilometrajeIngreso: Int? = null,
    val diagnostico: String? = null,
    val total: Double = 0.0,
    val confirmacionClienteEn: String? = null,
    val confirmacionRegistradaPorId: String? = null,
    val confirmacionCanal: String? = null,
    val activo: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

data class DetalleOrdenDto(
    val id: String,
    val ordenId: String,
    val servicio: ServicioResumenDto? = null,
    val refaccion: RefaccionResumenDto? = null,
    val descripcion: String,
    val cantidad: Double,
    val precioUnitario: Double,
    val subtotal: Double,
    val inventarioDevuelto: Boolean = false,
    val activo: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

// ---------- Requests de catálogos y usuarios ----------

data class CreateUsuarioRequest(
    val nombre: String,
    val apellido: String? = null,
    val email: String,
    val password: String,
    val telefono: String? = null,
    val rol: String,
    val tallerId: String? = null,
)

data class UpdateUsuarioRequest(
    val nombre: String? = null,
    val apellido: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val rol: String? = null,
    val tallerId: String? = null,
    val activo: Boolean? = null,
)

data class CreateClienteRequest(
    val nombre: String,
    val apellido: String? = null,
    val email: String,
    val password: String,
    val telefono: String? = null,
    val tallerId: String? = null,
)

data class UpdateClienteRequest(
    val nombre: String? = null,
    val apellido: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val password: String? = null,
    val activo: Boolean? = null,
)

data class VincularClienteRequest(
    val clienteId: String,
    val tallerId: String? = null,
)

data class CreateServicioRequest(
    val nombre: String,
    val descripcion: String? = null,
    val categoria: String,
    val precio: Double,
    val duracionMin: Int,
    val intervaloKm: Int? = null,
    val intervaloMeses: Int? = null,
)

data class UpdateServicioRequest(
    val nombre: String? = null,
    val descripcion: String? = null,
    val categoria: String? = null,
    val precio: Double? = null,
    val duracionMin: Int? = null,
    val intervaloKm: Int? = null,
    val intervaloMeses: Int? = null,
)

data class CreateRefaccionRequest(
    val codigo: String,
    val nombre: String,
    val descripcion: String? = null,
    val marca: String? = null,
    val tipo: String = "Refaccion",
    val stock: Int = 0,
    val stockMinimo: Int = 0,
    val precio: Double,
    val tallerId: String? = null,
)

data class UpdateRefaccionRequest(
    val codigo: String? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val marca: String? = null,
    val tipo: String? = null,
    val stock: Int? = null,
    val stockMinimo: Int? = null,
    val precio: Double? = null,
    val tallerId: String? = null,
)

data class RegisterMovementRequest(
    val tipo: String,
    val cantidad: Int? = null,
    val stockNuevo: Int? = null,
    val motivo: String,
)

data class CreateVehiculoRequest(
    val placa: String,
    val vin: String? = null,
    val marca: String,
    val modelo: String,
    val anio: Int,
    val color: String? = null,
    val kilometraje: Int = 0,
    val clienteId: String? = null,
    val tallerId: String? = null,
)

data class UpdateVehiculoRequest(
    val placa: String? = null,
    val vin: String? = null,
    val marca: String? = null,
    val modelo: String? = null,
    val anio: Int? = null,
    val color: String? = null,
    val kilometraje: Int? = null,
    val clienteId: String? = null,
    val tallerId: String? = null,
)

data class CreateOrdenRequest(
    val vehiculoId: String,
    val kilometrajeIngreso: Int,
    val fechaEstimadaEntrega: String? = null,
    val tallerId: String? = null,
    val mecanicoId: String? = null,
    val clienteId: String? = null,
    val fechaRecepcion: String? = null,
    val fechaEntrega: String? = null,
    val diagnostico: String? = null,
    val estado: String? = null,
)

data class UpdateOrdenRequest(
    val vehiculoId: String? = null,
    val kilometrajeIngreso: Int? = null,
    val fechaEstimadaEntrega: String? = null,
    val tallerId: String? = null,
    val mecanicoId: String? = null,
    val clienteId: String? = null,
    val fechaRecepcion: String? = null,
    val fechaEntrega: String? = null,
    val diagnostico: String? = null,
    val estado: String? = null,
)

data class CreateDetalleRequest(
    val ordenId: String,
    val servicioId: String? = null,
    val refaccionId: String? = null,
    val descripcion: String? = null,
    val cantidad: Int,
    val precioUnitario: Double? = null,
)

data class UpdateDetalleRequest(
    val servicioId: String? = null,
    val refaccionId: String? = null,
    val descripcion: String? = null,
    val cantidad: Int? = null,
    val precioUnitario: Double? = null,
)

// ---------- Notificaciones ----------

data class NotificacionDto(
    val id: String,
    val tipo: String,
    val titulo: String,
    val mensaje: String,
    val canal: String? = null,
    val leida: Boolean = false,
    val leidaEn: String? = null,
    val createdAt: String? = null,
    val metadata: Map<String, Any?>? = null,
)

data class NotificacionesCountDto(
    val count: Int,
)

data class MarcarNotificacionesDto(
    val updated: Int,
)

// ---------- Presupuestos ----------

data class LineaPresupuestoDto(
    val detalleOrdenId: String,
    val tipo: String,
    val descripcion: String,
    val cantidad: Double,
    val precioUnitario: Double,
    val subtotal: Double,
)

data class PresupuestoDto(
    val id: String,
    val ordenId: String,
    val version: Int,
    val estado: String,
    val lineas: List<LineaPresupuestoDto> = emptyList(),
    val subtotal: Double,
    val ivaTasa: Double,
    val iva: Double,
    val total: Double,
    val diagnosticoSnapshot: String? = null,
    val motivoRechazo: String? = null,
    val accionRechazo: String? = null,
    val resueltoEn: String? = null,
    val createdAt: String? = null,
)

data class RechazarPresupuestoRequest(
    val motivo: String,
    val accion: String,
)

// ---------- Citas ----------

data class CitaDto(
    val id: String,
    val tallerId: String,
    val clienteId: String,
    val vehiculoId: String,
    val servicioId: String? = null,
    val estacionId: String? = null,
    val mecanicoId: String? = null,
    val fechaInicio: String,
    val fechaFin: String,
    val servicioSolicitado: String,
    val estado: String,
    val motivoCancelacion: String? = null,
    val ordenId: String? = null,
    val createdAt: String? = null,
)

data class CreateCitaRequest(
    val vehiculoId: String,
    val fechaInicio: String,
    val tallerId: String? = null,
    val clienteId: String? = null,
    val servicioId: String? = null,
    val servicioSolicitado: String? = null,
)

data class ReprogramarCitaRequest(
    val fechaInicio: String,
)

data class ConfirmarCitaRequest(
    val mecanicoId: String? = null,
)

data class CancelarCitaRequest(
    val motivo: String? = null,
)

data class CheckInRequest(
    val kilometrajeIngreso: Int,
)

data class CheckInDto(
    val cita: CitaDto,
    val orden: OrdenDto,
)

data class SlotDto(
    val inicio: String,
    val fin: String,
    val estacionesLibres: Int = 0,
)

data class DisponibilidadDto(
    val tallerId: String,
    val fecha: String,
    val timezone: String,
    val duracionMin: Int,
    val slots: List<SlotDto> = emptyList(),
)

data class HorarioDto(
    val diaSemana: Int,
    val apertura: String,
    val cierre: String,
)

data class ReplaceHorariosRequest(
    val horarios: List<HorarioDto>,
)

// ---------- Portal del cliente ----------

data class OrdenActivaResumenDto(
    val ordenId: String,
    val folio: String,
    val estado: String,
    val placa: String,
    val fechaEstimadaEntrega: String? = null,
    val presupuestoPendiente: Int? = null,
    val mensajesNoLeidos: Int = 0,
)

data class ResumenPortalDto(
    val ordenesActivas: List<OrdenActivaResumenDto> = emptyList(),
    val proximaCita: CitaDto? = null,
    val notificacionesNoLeidas: Int = 0,
)

data class DetalleHistorialDto(
    val tipo: String,
    val descripcion: String,
    val cantidad: Double,
)

data class EventoHistorialDto(
    val tipo: String,
    val fecha: String,
    val folio: String,
    val total: Double,
    val ordenId: String? = null,
    val ventaId: String? = null,
    val estado: String? = null,
    val detalles: List<DetalleHistorialDto> = emptyList(),
)

data class ProximoServicioDto(
    val servicio: String,
    val km: Int? = null,
    val fecha: String? = null,
    val aproximado: Boolean = false,
)

data class ResumenHistorialDto(
    val ultimaOrden: String? = null,
    val totalServicios: Int = 0,
    val totalInvertido: Double = 0.0,
    val proximoServicioEstimado: ProximoServicioDto? = null,
)

data class HistorialVehiculoDto(
    val vehiculo: VehiculoDto,
    val resumen: ResumenHistorialDto,
    val eventos: List<EventoHistorialDto> = emptyList(),
)

data class FacturaLineaDto(
    val id: String,
    val tipo: String,
    val descripcion: String,
    val cantidad: Double,
    val precioUnitario: Double,
    val subtotal: Double,
)

data class FacturaDto(
    val id: String,
    val folio: String,
    val ordenId: String? = null,
    val fecha: String,
    val subtotal: Double,
    val descuento: Double = 0.0,
    val impuestos: Double = 0.0,
    val total: Double,
    val metodoPago: String? = null,
    val pagadaEn: String? = null,
    val lineas: List<FacturaLineaDto> = emptyList(),
)

// ---------- Seguimiento y mensajes de la orden ----------

data class TimelineItemDto(
    val estadoAnterior: String? = null,
    val estado: String,
    val fecha: String,
    val actorId: String? = null,
    val motivo: String? = null,
)

data class PresupuestoResumenDto(
    val version: Int,
    val estado: String,
    val total: Double,
)

data class SeguimientoOrdenDto(
    val ordenId: String,
    val folio: String,
    val estadoActual: String,
    val fechaRecepcion: String? = null,
    val fechaEstimadaEntrega: String? = null,
    val fechaEntrega: String? = null,
    val desviacionDias: Int? = null,
    val presupuestoVigente: PresupuestoResumenDto? = null,
    val mensajesNoLeidos: Int = 0,
    val timeline: List<TimelineItemDto> = emptyList(),
)

data class OrdenMensajeDto(
    val id: String,
    val ordenId: String,
    val autorId: String,
    val autorLado: String,
    val tipo: String,
    val cuerpo: String,
    val presupuestoId: String? = null,
    val leidoPorClienteEn: String? = null,
    val leidoPorTallerEn: String? = null,
    val createdAt: String,
)

data class CreateMensajeRequest(
    val cuerpo: String,
    val tipo: String = "MENSAJE",
    val presupuestoVersion: Int? = null,
)

// ---------- Ventas (cobro) ----------

data class VentaLineaDto(
    val id: String,
    val tipo: String,
    val descripcion: String,
    val cantidad: Double,
    val precioUnitario: Double,
    val subtotal: Double,
    val cantidadDevuelta: Double = 0.0,
)

data class VentaDto(
    val id: String,
    val folio: String,
    val ordenId: String? = null,
    val clienteId: String? = null,
    val tallerId: String,
    val fecha: String,
    val subtotal: Double,
    val descuento: Double = 0.0,
    val impuestos: Double = 0.0,
    val total: Double,
    val estado: String,
    val metodoPago: String? = null,
    val referenciaPago: String? = null,
    val pagadaEn: String? = null,
    val canceladaEn: String? = null,
    val motivoCancelacion: String? = null,
    val lineas: List<VentaLineaDto> = emptyList(),
)

/**
 * Alta de venta. Con `ordenId` (orden `Entregado`) las líneas salen de la orden;
 * sin orden es venta de mostrador y requiere `lineas`. Con `metodoPago` nace
 * `Pagada`; sin él, `Pendiente`. Gson omite los `null`.
 */
data class CreateVentaRequest(
    val ordenId: String? = null,
    val tallerId: String? = null,
    val clienteId: String? = null,
    val metodoPago: String? = null,
    val referenciaPago: String? = null,
    val descuento: Double? = null,
    val impuestos: Double? = null,
    val lineas: List<LineaVentaRequest>? = null,
)

/** Línea de mostrador: `Refaccion` (precio del catálogo) o `Producto` (libre). */
data class LineaVentaRequest(
    val tipo: String,
    val cantidad: Int,
    val refaccionId: String? = null,
    val descripcion: String? = null,
    val precioUnitario: Double? = null,
)

data class RegistrarPagoRequest(
    val metodoPago: String,
    val referenciaPago: String? = null,
)

data class CancelarVentaRequest(
    val motivo: String,
)

// ---------- Solicitudes de cancelación de órdenes ----------

data class SolicitudOrdenInfoDto(
    val id: String,
    val folio: String,
    val tallerId: String,
    val estado: String,
)

data class SolicitudCancelacionDto(
    val id: String,
    val ordenId: String,
    val solicitadoPorId: String,
    val motivo: String,
    val estado: String,
    val resueltoPorId: String? = null,
    val resolucionComentario: String? = null,
    val resueltaEn: String? = null,
    val createdAt: String,
    val orden: SolicitudOrdenInfoDto? = null,
)

data class SolicitarCancelacionRequest(
    val motivo: String,
)

/** `decision`: `Aceptar` (cancela la orden y libera stock) o `Rechazar`. */
data class ResolverCancelacionRequest(
    val decision: String,
    val comentario: String? = null,
)
