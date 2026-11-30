package com.example.aceiterosready.data.repository

import com.example.aceiterosready.data.model.FacturaDto
import com.example.aceiterosready.data.model.HistorialVehiculoDto
import com.example.aceiterosready.data.model.ResumenPortalDto
import com.example.aceiterosready.data.network.ApiClient
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.PagedData

class PortalClienteRepository(
    private val apiClient: ApiClient,
) {
    suspend fun resumen(): ApiResult<ResumenPortalDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.portalResumen(bearer) }

    // shortcut: trae los primeros 100 eventos sin paginar, paginar si un vehículo acumula más.
    suspend fun historialVehiculo(vehiculoId: String): ApiResult<HistorialVehiculoDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.portalHistorialVehiculo(bearer, vehiculoId)
        }

    suspend fun facturas(page: Int = 1, limit: Int = 20): ApiResult<PagedData<FacturaDto>> =
        apiClient.authenticatedPagedCall { bearer ->
            apiClient.api.portalFacturas(bearer, page = page, limit = limit)
        }

    suspend fun factura(id: String): ApiResult<FacturaDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.portalFactura(bearer, id) }
}
