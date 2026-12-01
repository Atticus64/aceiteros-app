package com.example.aceiterosready.data.repository

import com.example.aceiterosready.data.model.CancelarVentaRequest
import com.example.aceiterosready.data.model.CreateVentaRequest
import com.example.aceiterosready.data.model.LineaVentaRequest
import com.example.aceiterosready.data.model.RegistrarPagoRequest
import com.example.aceiterosready.data.model.VentaDto
import com.example.aceiterosready.data.network.ApiClient
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.PagedData

class VentaRepository(
    private val apiClient: ApiClient,
) {
    suspend fun listVentas(
        estado: String? = null,
        folio: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<PagedData<VentaDto>> = apiClient.authenticatedPagedCall { bearer ->
        apiClient.api.listVentas(bearer, page = page, limit = limit, estado = estado, folio = folio)
    }

    /** Venta ligada a una orden; `Success(null)` si todavía no se ha generado. */
    suspend fun findByOrden(ordenId: String): ApiResult<VentaDto?> =
        when (val result = apiClient.authenticatedCall { bearer ->
            apiClient.api.listVentas(bearer, limit = 1, ordenId = ordenId)
        }) {
            is ApiResult.Success -> ApiResult.Success(result.data.firstOrNull())
            is ApiResult.HttpError -> result
            is ApiResult.NetworkError -> result
            is ApiResult.Unexpected -> result
        }

    suspend fun getVenta(id: String): ApiResult<VentaDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.getVenta(bearer, id) }

    suspend fun crearDesdeOrden(ordenId: String, tallerId: String?): ApiResult<VentaDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.createVenta(bearer, CreateVentaRequest(ordenId = ordenId, tallerId = tallerId))
        }

    /** Venta de mostrador; descuenta stock de las refacciones en el backend. */
    suspend fun crearMostrador(
        tallerId: String?,
        clienteId: String?,
        lineas: List<LineaVentaRequest>,
        descuento: Double,
        impuestos: Double,
        metodoPago: String?,
        referenciaPago: String?,
    ): ApiResult<VentaDto> = apiClient.authenticatedCall { bearer ->
        apiClient.api.createVenta(
            bearer,
            CreateVentaRequest(
                tallerId = tallerId,
                clienteId = clienteId,
                metodoPago = metodoPago,
                referenciaPago = referenciaPago?.takeIf { metodoPago != null && it.isNotBlank() },
                descuento = descuento,
                impuestos = impuestos,
                lineas = lineas,
            ),
        )
    }

    suspend fun registrarPago(
        id: String,
        metodoPago: String,
        referenciaPago: String?,
    ): ApiResult<VentaDto> = apiClient.authenticatedCall { bearer ->
        apiClient.api.registrarPago(
            bearer,
            id,
            RegistrarPagoRequest(metodoPago, referenciaPago?.takeIf { it.isNotBlank() }),
        )
    }

    suspend fun cancelar(id: String, motivo: String): ApiResult<VentaDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.cancelarVenta(bearer, id, CancelarVentaRequest(motivo))
        }
}
