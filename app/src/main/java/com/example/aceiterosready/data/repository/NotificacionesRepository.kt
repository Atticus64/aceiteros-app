package com.example.aceiterosready.data.repository

import com.example.aceiterosready.data.model.MarcarNotificacionesDto
import com.example.aceiterosready.data.model.NotificacionDto
import com.example.aceiterosready.data.model.NotificacionesCountDto
import com.example.aceiterosready.data.network.ApiClient
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.PagedData

class NotificacionesRepository(
    private val apiClient: ApiClient,
) {
    suspend fun list(
        page: Int = 1,
        limit: Int = 100,
        leida: Boolean? = null,
    ): ApiResult<PagedData<NotificacionDto>> = apiClient.authenticatedPagedCall { bearer ->
        apiClient.api.listNotificaciones(
            bearer = bearer,
            page = page,
            limit = limit,
            leida = leida,
        )
    }

    suspend fun unreadCount(): ApiResult<NotificacionesCountDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.countNotificacionesSinLeer(bearer)
        }

    suspend fun markRead(id: String): ApiResult<NotificacionDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.marcarNotificacionLeida(bearer, id)
        }

    suspend fun markAllRead(): ApiResult<MarcarNotificacionesDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.marcarTodasNotificacionesLeidas(bearer)
        }
}
