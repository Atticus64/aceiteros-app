package com.example.aceiterosready.data.api

import com.example.aceiterosready.data.model.CancelarCitaRequest
import com.example.aceiterosready.data.model.ChangePasswordRequest
import com.example.aceiterosready.data.model.CheckInDto
import com.example.aceiterosready.data.model.CheckInRequest
import com.example.aceiterosready.data.model.CitaDto
import com.example.aceiterosready.data.model.ConfirmarCitaRequest
import com.example.aceiterosready.data.model.CreateCitaRequest
import com.example.aceiterosready.data.model.DisponibilidadDto
import com.example.aceiterosready.data.model.FacturaDto
import com.example.aceiterosready.data.model.HistorialVehiculoDto
import com.example.aceiterosready.data.model.HorarioDto
import com.example.aceiterosready.data.model.PresupuestoDto
import com.example.aceiterosready.data.model.RechazarPresupuestoRequest
import com.example.aceiterosready.data.model.ReplaceHorariosRequest
import com.example.aceiterosready.data.model.ReprogramarCitaRequest
import com.example.aceiterosready.data.model.ResumenPortalDto
import com.example.aceiterosready.data.model.ClienteDto
import com.example.aceiterosready.data.model.CancelarVentaRequest
import com.example.aceiterosready.data.model.CreateClienteRequest
import com.example.aceiterosready.data.model.ResolverCancelacionRequest
import com.example.aceiterosready.data.model.SolicitarCancelacionRequest
import com.example.aceiterosready.data.model.SolicitudCancelacionDto
import com.example.aceiterosready.data.model.CreateVentaRequest
import com.example.aceiterosready.data.model.RegistrarPagoRequest
import com.example.aceiterosready.data.model.VentaDto
import com.example.aceiterosready.data.model.CreateMensajeRequest
import com.example.aceiterosready.data.model.OrdenMensajeDto
import com.example.aceiterosready.data.model.SeguimientoOrdenDto
import com.example.aceiterosready.data.model.CreateDetalleRequest
import com.example.aceiterosready.data.model.CreateOrdenRequest
import com.example.aceiterosready.data.model.CreateRefaccionRequest
import com.example.aceiterosready.data.model.CreateServicioRequest
import com.example.aceiterosready.data.model.CreateUsuarioRequest
import com.example.aceiterosready.data.model.CreateVehiculoRequest
import com.example.aceiterosready.data.model.DetalleOrdenDto
import com.example.aceiterosready.data.model.LoginData
import com.example.aceiterosready.data.model.LoginRequest
import com.example.aceiterosready.data.model.MarcarNotificacionesDto
import com.example.aceiterosready.data.model.MovimientoInventarioDto
import com.example.aceiterosready.data.model.NotificacionDto
import com.example.aceiterosready.data.model.NotificacionesCountDto
import com.example.aceiterosready.data.model.OrdenDto
import com.example.aceiterosready.data.model.RefaccionDto
import com.example.aceiterosready.data.model.RefreshTokenRequest
import com.example.aceiterosready.data.model.RegisterMovementRequest
import com.example.aceiterosready.data.model.RegisterRequest
import com.example.aceiterosready.data.model.RolDto
import com.example.aceiterosready.data.model.ServicioDto
import com.example.aceiterosready.data.model.TallerDto
import com.example.aceiterosready.data.model.TokensDto
import com.example.aceiterosready.data.model.UpdateClienteRequest
import com.example.aceiterosready.data.model.UpdateDetalleRequest
import com.example.aceiterosready.data.model.UpdateOrdenRequest
import com.example.aceiterosready.data.model.UpdateProfileRequest
import com.example.aceiterosready.data.model.UpdateRefaccionRequest
import com.example.aceiterosready.data.model.UpdateServicioRequest
import com.example.aceiterosready.data.model.UpdateUsuarioRequest
import com.example.aceiterosready.data.model.UpdateVehiculoRequest
import com.example.aceiterosready.data.model.UserDto
import com.example.aceiterosready.data.model.VehiculoDto
import com.example.aceiterosready.data.model.VincularClienteRequest
import com.example.aceiterosready.data.network.ApiEnvelope
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {


    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiEnvelope<LoginData>>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiEnvelope<UserDto>>

    @POST("auth/refresh-token")
    suspend fun refreshToken(
        @Body body: RefreshTokenRequest,
    ): Response<ApiEnvelope<TokensDto>>

    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") bearer: String,
        @Body body: RefreshTokenRequest,
    ): Response<Unit>

    @GET("auth/me")
    suspend fun me(
        @Header("Authorization") bearer: String,
    ): Response<ApiEnvelope<UserDto>>

    @PATCH("auth/me")
    suspend fun updateMe(
        @Header("Authorization") bearer: String,
        @Body body: UpdateProfileRequest,
    ): Response<ApiEnvelope<UserDto>>

    @PATCH("auth/password")
    suspend fun changePassword(
        @Header("Authorization") bearer: String,
        @Body body: ChangePasswordRequest,
    ): Response<Unit>


    @GET("usuarios")
    suspend fun listUsuarios(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("rol") rol: String? = null,
        @Query("search") search: String? = null,
        @Query("activo") activo: Boolean? = null,
    ): Response<ApiEnvelope<List<UserDto>>>

    @GET("usuarios/{id}")
    suspend fun getUsuario(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<UserDto>>

    @POST("usuarios")
    suspend fun createUsuario(
        @Header("Authorization") bearer: String,
        @Body body: CreateUsuarioRequest,
    ): Response<ApiEnvelope<UserDto>>

    @PATCH("usuarios/{id}")
    suspend fun updateUsuario(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: UpdateUsuarioRequest,
    ): Response<ApiEnvelope<UserDto>>

    @DELETE("usuarios/{id}")
    suspend fun deleteUsuario(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<Unit>

    @GET("usuarios/mecanicos")
    suspend fun listMecanicos(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
        @Query("activo") activo: Boolean? = null,
    ): Response<ApiEnvelope<List<UserDto>>>

    @GET("clientes")
    suspend fun listClientes(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
    ): Response<ApiEnvelope<List<ClienteDto>>>

    @GET("clientes/{id}")
    suspend fun getCliente(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<ClienteDto>>

    @GET("clientes/buscar")
    suspend fun buscarCliente(
        @Header("Authorization") bearer: String,
        @Query("email") email: String? = null,
        @Query("telefono") telefono: String? = null,
    ): Response<ApiEnvelope<ClienteDto>>

    @POST("clientes")
    suspend fun createCliente(
        @Header("Authorization") bearer: String,
        @Body body: CreateClienteRequest,
    ): Response<ApiEnvelope<ClienteDto>>

    @PATCH("clientes/{id}")
    suspend fun updateCliente(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: UpdateClienteRequest,
    ): Response<ApiEnvelope<ClienteDto>>

    @POST("clientes/vincular")
    suspend fun vincularCliente(
        @Header("Authorization") bearer: String,
        @Body body: VincularClienteRequest,
    ): Response<ApiEnvelope<ClienteDto>>

    @GET("roles")
    suspend fun listRoles(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<RolDto>>>


    @GET("talleres")
    suspend fun listTalleres(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
        @Query("activo") activo: Boolean? = null,
    ): Response<ApiEnvelope<List<TallerDto>>>

    @GET("talleres/{id}")
    suspend fun getTaller(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<TallerDto>>


    @GET("servicios")
    suspend fun listServicios(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
        @Query("categoria") categoria: String? = null,
        @Query("activo") activo: Boolean? = null,
    ): Response<ApiEnvelope<List<ServicioDto>>>

    @GET("servicios/{id}")
    suspend fun getServicio(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<ServicioDto>>

    @POST("servicios")
    suspend fun createServicio(
        @Header("Authorization") bearer: String,
        @Body body: CreateServicioRequest,
    ): Response<ApiEnvelope<ServicioDto>>

    @PATCH("servicios/{id}")
    suspend fun updateServicio(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: UpdateServicioRequest,
    ): Response<ApiEnvelope<ServicioDto>>

    @DELETE("servicios/{id}")
    suspend fun deleteServicio(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<Unit>


    @GET("refacciones")
    suspend fun listRefacciones(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
        @Query("tipo") tipo: String? = null,
        @Query("activo") activo: Boolean? = null,
        @Query("tallerId") tallerId: String? = null,
    ): Response<ApiEnvelope<List<RefaccionDto>>>

    @GET("refacciones/{id}")
    suspend fun getRefaccion(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<RefaccionDto>>

    @POST("refacciones")
    suspend fun createRefaccion(
        @Header("Authorization") bearer: String,
        @Body body: CreateRefaccionRequest,
    ): Response<ApiEnvelope<RefaccionDto>>

    @PATCH("refacciones/{id}")
    suspend fun updateRefaccion(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: UpdateRefaccionRequest,
    ): Response<ApiEnvelope<RefaccionDto>>

    @DELETE("refacciones/{id}")
    suspend fun deleteRefaccion(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<Unit>

    @GET("refacciones/{id}/movimientos")
    suspend fun listMovimientos(
        @Header("Authorization") bearer: String,
        @Path("id") refaccionId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<MovimientoInventarioDto>>>

    @POST("refacciones/{id}/movimientos")
    suspend fun createMovimiento(
        @Header("Authorization") bearer: String,
        @Path("id") refaccionId: String,
        @Body body: RegisterMovementRequest,
    ): Response<ApiEnvelope<RefaccionDto>>


    @GET("vehiculos")
    suspend fun listVehiculos(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("search") search: String? = null,
        @Query("clienteId") clienteId: String? = null,
        @Query("tallerId") tallerId: String? = null,
        @Query("activo") activo: Boolean? = null,
    ): Response<ApiEnvelope<List<VehiculoDto>>>

    @GET("vehiculos/{id}")
    suspend fun getVehiculo(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<VehiculoDto>>

    @POST("vehiculos")
    suspend fun createVehiculo(
        @Header("Authorization") bearer: String,
        @Body body: CreateVehiculoRequest,
    ): Response<ApiEnvelope<VehiculoDto>>

    @PATCH("vehiculos/{id}")
    suspend fun updateVehiculo(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: UpdateVehiculoRequest,
    ): Response<ApiEnvelope<VehiculoDto>>

    @DELETE("vehiculos/{id}")
    suspend fun deleteVehiculo(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<Unit>


    @GET("ordenes")
    suspend fun listOrdenes(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("estado") estado: String? = null,
        @Query("folio") folio: String? = null,
        @Query("mecanicoId") mecanicoId: String? = null,
        @Query("clienteId") clienteId: String? = null,
        @Query("activo") activo: Boolean? = null,
    ): Response<ApiEnvelope<List<OrdenDto>>>

    @GET("ordenes/{id}")
    suspend fun getOrden(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<OrdenDto>>

    @POST("ordenes")
    suspend fun createOrden(
        @Header("Authorization") bearer: String,
        @Body body: CreateOrdenRequest,
    ): Response<ApiEnvelope<OrdenDto>>

    @PATCH("ordenes/{id}")
    suspend fun updateOrden(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: UpdateOrdenRequest,
    ): Response<ApiEnvelope<OrdenDto>>

    @POST("ordenes/{id}/confirmar-entrega")
    suspend fun confirmarEntrega(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<OrdenDto>>


    @GET("detalleordenes")
    suspend fun listDetalles(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("ordenId") ordenId: String,
        @Query("activo") activo: Boolean? = null,
    ): Response<ApiEnvelope<List<DetalleOrdenDto>>>

    @POST("detalleordenes")
    suspend fun createDetalle(
        @Header("Authorization") bearer: String,
        @Body body: CreateDetalleRequest,
    ): Response<ApiEnvelope<DetalleOrdenDto>>

    @PATCH("detalleordenes/{id}")
    suspend fun updateDetalle(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: UpdateDetalleRequest,
    ): Response<ApiEnvelope<DetalleOrdenDto>>

    @DELETE("detalleordenes/{id}")
    suspend fun deleteDetalle(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<Unit>

    @GET("notificaciones")
    suspend fun listNotificaciones(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
        @Query("leida") leida: Boolean? = null,
    ): Response<ApiEnvelope<List<NotificacionDto>>>

    @GET("notificaciones/unread-count")
    suspend fun countNotificacionesSinLeer(
        @Header("Authorization") bearer: String,
    ): Response<ApiEnvelope<NotificacionesCountDto>>

    @PATCH("notificaciones/{id}/leer")
    suspend fun marcarNotificacionLeida(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<NotificacionDto>>

    @PATCH("notificaciones/leer-todas")
    suspend fun marcarTodasNotificacionesLeidas(
        @Header("Authorization") bearer: String,
    ): Response<ApiEnvelope<MarcarNotificacionesDto>>

    // ---------- Presupuestos ----------

    @GET("ordenes/{id}/presupuesto")
    suspend fun getPresupuesto(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
    ): Response<ApiEnvelope<PresupuestoDto>>

    @POST("ordenes/{id}/presupuesto")
    suspend fun generarPresupuesto(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
    ): Response<ApiEnvelope<PresupuestoDto>>

    @PATCH("ordenes/{id}/presupuesto/{version}/aprobar")
    suspend fun aprobarPresupuesto(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
        @Path("version") version: Int,
    ): Response<ApiEnvelope<PresupuestoDto>>

    @PATCH("ordenes/{id}/presupuesto/{version}/rechazar")
    suspend fun rechazarPresupuesto(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
        @Path("version") version: Int,
        @Body body: RechazarPresupuestoRequest,
    ): Response<ApiEnvelope<PresupuestoDto>>

    // ---------- Seguimiento y mensajes ----------

    @GET("ordenes/{id}/seguimiento")
    suspend fun getSeguimiento(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
    ): Response<ApiEnvelope<SeguimientoOrdenDto>>

    @GET("ordenes/{id}/mensajes")
    suspend fun listMensajes(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
        @Query("since") since: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<List<OrdenMensajeDto>>>

    @POST("ordenes/{id}/mensajes")
    suspend fun createMensaje(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
        @Body body: CreateMensajeRequest,
    ): Response<ApiEnvelope<OrdenMensajeDto>>

    @PATCH("ordenes/{id}/mensajes/{mensajeId}/leido")
    suspend fun marcarMensajeLeido(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
        @Path("mensajeId") mensajeId: String,
    ): Response<ApiEnvelope<OrdenMensajeDto>>

    // ---------- Ventas ----------

    @GET("ventas")
    suspend fun listVentas(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("estado") estado: String? = null,
        @Query("ordenId") ordenId: String? = null,
        @Query("folio") folio: String? = null,
    ): Response<ApiEnvelope<List<VentaDto>>>

    @GET("ventas/{id}")
    suspend fun getVenta(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<VentaDto>>

    @POST("ventas")
    suspend fun createVenta(
        @Header("Authorization") bearer: String,
        @Body body: CreateVentaRequest,
    ): Response<ApiEnvelope<VentaDto>>

    @PATCH("ventas/{id}/pago")
    suspend fun registrarPago(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: RegistrarPagoRequest,
    ): Response<ApiEnvelope<VentaDto>>

    @POST("ventas/{id}/cancelar")
    suspend fun cancelarVenta(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: CancelarVentaRequest,
    ): Response<ApiEnvelope<VentaDto>>

    // ---------- Solicitudes de cancelación ----------

    @GET("ordenes/solicitudes-cancelacion")
    suspend fun listSolicitudesCancelacion(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("estado") estado: String? = null,
        @Query("ordenId") ordenId: String? = null,
    ): Response<ApiEnvelope<List<SolicitudCancelacionDto>>>

    @POST("ordenes/{id}/solicitud-cancelacion")
    suspend fun solicitarCancelacion(
        @Header("Authorization") bearer: String,
        @Path("id") ordenId: String,
        @Body body: SolicitarCancelacionRequest,
    ): Response<ApiEnvelope<SolicitudCancelacionDto>>

    /** Ojo: `{id}` es el id de la solicitud, no el de la orden. */
    @POST("ordenes/{id}/solicitud-cancelacion/resolver")
    suspend fun resolverCancelacion(
        @Header("Authorization") bearer: String,
        @Path("id") solicitudId: String,
        @Body body: ResolverCancelacionRequest,
    ): Response<ApiEnvelope<SolicitudCancelacionDto>>

    // ---------- Citas ----------

    @GET("citas")
    suspend fun listCitas(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
        @Query("order") order: String = "ASC",
        @Query("estado") estado: String? = null,
    ): Response<ApiEnvelope<List<CitaDto>>>

    @GET("citas/{id}")
    suspend fun getCita(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<CitaDto>>

    @GET("citas/disponibilidad")
    suspend fun disponibilidad(
        @Header("Authorization") bearer: String,
        @Query("tallerId") tallerId: String,
        @Query("fecha") fecha: String,
        @Query("servicioId") servicioId: String? = null,
    ): Response<ApiEnvelope<DisponibilidadDto>>

    @POST("citas")
    suspend fun createCita(
        @Header("Authorization") bearer: String,
        @Body body: CreateCitaRequest,
    ): Response<ApiEnvelope<CitaDto>>

    @PATCH("citas/{id}")
    suspend fun reprogramarCita(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: ReprogramarCitaRequest,
    ): Response<ApiEnvelope<CitaDto>>

    @POST("citas/{id}/confirmar")
    suspend fun confirmarCita(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: ConfirmarCitaRequest,
    ): Response<ApiEnvelope<CitaDto>>

    @POST("citas/{id}/cancelar")
    suspend fun cancelarCita(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: CancelarCitaRequest,
    ): Response<ApiEnvelope<CitaDto>>

    @POST("citas/{id}/check-in")
    suspend fun checkInCita(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
        @Body body: CheckInRequest,
    ): Response<ApiEnvelope<CheckInDto>>

    @GET("talleres/{id}/horarios")
    suspend fun getHorarios(
        @Header("Authorization") bearer: String,
        @Path("id") tallerId: String,
    ): Response<ApiEnvelope<List<HorarioDto>>>

    @PUT("talleres/{id}/horarios")
    suspend fun replaceHorarios(
        @Header("Authorization") bearer: String,
        @Path("id") tallerId: String,
        @Body body: ReplaceHorariosRequest,
    ): Response<ApiEnvelope<List<HorarioDto>>>

    // ---------- Portal del cliente ----------

    @GET("cliente/resumen")
    suspend fun portalResumen(
        @Header("Authorization") bearer: String,
    ): Response<ApiEnvelope<ResumenPortalDto>>

    @GET("cliente/vehiculos/{id}/historial")
    suspend fun portalHistorialVehiculo(
        @Header("Authorization") bearer: String,
        @Path("id") vehiculoId: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 100,
    ): Response<ApiEnvelope<HistorialVehiculoDto>>

    @GET("cliente/facturas")
    suspend fun portalFacturas(
        @Header("Authorization") bearer: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20,
    ): Response<ApiEnvelope<List<FacturaDto>>>

    @GET("cliente/facturas/{id}")
    suspend fun portalFactura(
        @Header("Authorization") bearer: String,
        @Path("id") id: String,
    ): Response<ApiEnvelope<FacturaDto>>
}
