package com.example.aceiterosready.data.repository

import com.example.aceiterosready.data.model.CreateDetalleRequest
import com.example.aceiterosready.data.model.CreateMensajeRequest
import com.example.aceiterosready.data.model.CreateOrdenRequest
import com.example.aceiterosready.data.model.DetalleOrdenDto
import com.example.aceiterosready.data.model.OrdenDto
import com.example.aceiterosready.data.model.OrdenMensajeDto
import com.example.aceiterosready.data.model.PresupuestoDto
import com.example.aceiterosready.data.model.RechazarPresupuestoRequest
import com.example.aceiterosready.data.model.ResolverCancelacionRequest
import com.example.aceiterosready.data.model.SeguimientoOrdenDto
import com.example.aceiterosready.data.model.SolicitarCancelacionRequest
import com.example.aceiterosready.data.model.SolicitudCancelacionDto
import com.example.aceiterosready.data.model.UpdateDetalleRequest
import com.example.aceiterosready.data.model.UpdateOrdenRequest
import com.example.aceiterosready.data.network.ApiClient
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.PagedData

class OrdenRepository(
    private val apiClient: ApiClient,
) {
    suspend fun listOrdenes(
        estado: String? = null,
        folio: String? = null,
        mecanicoId: String? = null,
        clienteId: String? = null,
        activo: Boolean? = null,
        page: Int = 1,
        limit: Int = 100,
    ): ApiResult<List<OrdenDto>> = apiClient.authenticatedCall { bearer ->
        apiClient.api.listOrdenes(
            bearer = bearer,
            page = page,
            limit = limit,
            estado = estado,
            folio = folio,
            mecanicoId = mecanicoId,
            clienteId = clienteId,
            activo = activo,
        )
    }

    suspend fun listOrdenesPaged(
        estado: String? = null,
        folio: String? = null,
        mecanicoId: String? = null,
        clienteId: String? = null,
        activo: Boolean? = null,
        page: Int = 1,
        limit: Int = 100,
    ): ApiResult<PagedData<OrdenDto>> = apiClient.authenticatedPagedCall { bearer ->
        apiClient.api.listOrdenes(
            bearer = bearer,
            page = page,
            limit = limit,
            estado = estado,
            folio = folio,
            mecanicoId = mecanicoId,
            clienteId = clienteId,
            activo = activo,
        )
    }

    suspend fun getOrden(id: String): ApiResult<OrdenDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.getOrden(bearer, id) }

    suspend fun createOrden(request: CreateOrdenRequest): ApiResult<OrdenDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.createOrden(bearer, request) }

    suspend fun updateOrden(id: String, request: UpdateOrdenRequest): ApiResult<OrdenDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.updateOrden(bearer, id, request) }

    suspend fun confirmarEntrega(id: String): ApiResult<OrdenDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.confirmarEntrega(bearer, id) }

    suspend fun listDetalles(
        ordenId: String,
        page: Int = 1,
        limit: Int = 100,
        activo: Boolean? = null,
    ): ApiResult<List<DetalleOrdenDto>> = apiClient.authenticatedCall { bearer ->
        apiClient.api.listDetalles(
            bearer,
            page = page,
            limit = limit,
            ordenId = ordenId,
            activo = activo,
        )
    }

    suspend fun createDetalle(request: CreateDetalleRequest): ApiResult<DetalleOrdenDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.createDetalle(bearer, request) }

    suspend fun updateDetalle(
        id: String,
        request: UpdateDetalleRequest,
    ): ApiResult<DetalleOrdenDto> = apiClient.authenticatedCall { bearer ->
        apiClient.api.updateDetalle(bearer, id, request)
    }

    suspend fun deleteDetalle(id: String): ApiResult<Unit> =
        apiClient.authenticatedUnitCall { bearer -> apiClient.api.deleteDetalle(bearer, id) }

    /** Presupuesto vigente; `Success(null)` si la orden aún no tiene uno (404). */
    suspend fun getPresupuesto(ordenId: String): ApiResult<PresupuestoDto?> =
        when (val result = apiClient.authenticatedCall { bearer ->
            apiClient.api.getPresupuesto(bearer, ordenId)
        }) {
            is ApiResult.HttpError -> if (result.status == 404) ApiResult.Success(null) else result
            else -> result
        }

    suspend fun generarPresupuesto(ordenId: String): ApiResult<PresupuestoDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.generarPresupuesto(bearer, ordenId) }

    suspend fun aprobarPresupuesto(ordenId: String, version: Int): ApiResult<PresupuestoDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.aprobarPresupuesto(bearer, ordenId, version)
        }

    suspend fun rechazarPresupuesto(
        ordenId: String,
        version: Int,
        motivo: String,
        accion: String,
    ): ApiResult<PresupuestoDto> = apiClient.authenticatedCall { bearer ->
        apiClient.api.rechazarPresupuesto(
            bearer,
            ordenId,
            version,
            RechazarPresupuestoRequest(motivo, accion),
        )
    }

    suspend fun getSeguimiento(ordenId: String): ApiResult<SeguimientoOrdenDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.getSeguimiento(bearer, ordenId) }

    /** Mensajes en orden cronológico; con `since` sólo los posteriores (polling). */
    suspend fun listMensajes(ordenId: String, since: String? = null): ApiResult<List<OrdenMensajeDto>> =
        apiClient.authenticatedCall { bearer -> apiClient.api.listMensajes(bearer, ordenId, since) }

    suspend fun enviarMensaje(
        ordenId: String,
        cuerpo: String,
        hallazgo: Boolean = false,
        presupuestoVersion: Int? = null,
    ): ApiResult<OrdenMensajeDto> = apiClient.authenticatedCall { bearer ->
        apiClient.api.createMensaje(
            bearer,
            ordenId,
            CreateMensajeRequest(
                cuerpo = cuerpo,
                tipo = if (hallazgo) "HALLAZGO" else "MENSAJE",
                presupuestoVersion = if (hallazgo) presupuestoVersion else null,
            ),
        )
    }

    suspend fun marcarMensajeLeido(ordenId: String, mensajeId: String): ApiResult<OrdenMensajeDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.marcarMensajeLeido(bearer, ordenId, mensajeId)
        }

    suspend fun listSolicitudesCancelacion(
        estado: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<PagedData<SolicitudCancelacionDto>> = apiClient.authenticatedPagedCall { bearer ->
        apiClient.api.listSolicitudesCancelacion(bearer, page = page, limit = limit, estado = estado)
    }

    /** Solicitud más reciente de la orden, o `Success(null)` si no hay ninguna. */
    suspend fun ultimaSolicitudCancelacion(ordenId: String): ApiResult<SolicitudCancelacionDto?> =
        when (val result = apiClient.authenticatedCall { bearer ->
            apiClient.api.listSolicitudesCancelacion(bearer, limit = 100, ordenId = ordenId)
        }) {
            is ApiResult.Success -> ApiResult.Success(result.data.maxByOrNull { it.createdAt })
            is ApiResult.HttpError -> result
            is ApiResult.NetworkError -> result
            is ApiResult.Unexpected -> result
        }

    suspend fun solicitarCancelacion(ordenId: String, motivo: String): ApiResult<SolicitudCancelacionDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.solicitarCancelacion(bearer, ordenId, SolicitarCancelacionRequest(motivo.trim()))
        }

    suspend fun resolverCancelacion(
        solicitudId: String,
        aceptar: Boolean,
        comentario: String?,
    ): ApiResult<SolicitudCancelacionDto> = apiClient.authenticatedCall { bearer ->
        apiClient.api.resolverCancelacion(
            bearer,
            solicitudId,
            ResolverCancelacionRequest(
                decision = if (aceptar) "Aceptar" else "Rechazar",
                comentario = comentario?.trim()?.takeIf { it.isNotEmpty() },
            ),
        )
    }
}
