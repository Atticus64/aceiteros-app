package com.example.aceiterosready.data.repository

import com.example.aceiterosready.data.model.CancelarCitaRequest
import com.example.aceiterosready.data.model.CheckInDto
import com.example.aceiterosready.data.model.CheckInRequest
import com.example.aceiterosready.data.model.CitaDto
import com.example.aceiterosready.data.model.ConfirmarCitaRequest
import com.example.aceiterosready.data.model.CreateCitaRequest
import com.example.aceiterosready.data.model.DisponibilidadDto
import com.example.aceiterosready.data.model.HorarioDto
import com.example.aceiterosready.data.model.ReplaceHorariosRequest
import com.example.aceiterosready.data.model.ReprogramarCitaRequest
import com.example.aceiterosready.data.network.ApiClient
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.PagedData

class CitaRepository(
    private val apiClient: ApiClient,
) {
    suspend fun listCitas(
        estado: String? = null,
        page: Int = 1,
        limit: Int = 20,
    ): ApiResult<PagedData<CitaDto>> = apiClient.authenticatedPagedCall { bearer ->
        apiClient.api.listCitas(bearer, page = page, limit = limit, estado = estado)
    }

    suspend fun getCita(id: String): ApiResult<CitaDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.getCita(bearer, id) }

    suspend fun disponibilidad(
        tallerId: String,
        fecha: String,
        servicioId: String? = null,
    ): ApiResult<DisponibilidadDto> = apiClient.authenticatedCall { bearer ->
        apiClient.api.disponibilidad(bearer, tallerId, fecha, servicioId)
    }

    suspend fun createCita(request: CreateCitaRequest): ApiResult<CitaDto> =
        apiClient.authenticatedCall { bearer -> apiClient.api.createCita(bearer, request) }

    suspend fun reprogramar(id: String, fechaInicio: String): ApiResult<CitaDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.reprogramarCita(bearer, id, ReprogramarCitaRequest(fechaInicio))
        }

    suspend fun confirmar(id: String, mecanicoId: String?): ApiResult<CitaDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.confirmarCita(bearer, id, ConfirmarCitaRequest(mecanicoId))
        }

    suspend fun cancelar(id: String, motivo: String?): ApiResult<CitaDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.cancelarCita(bearer, id, CancelarCitaRequest(motivo))
        }

    suspend fun checkIn(id: String, kilometrajeIngreso: Int): ApiResult<CheckInDto> =
        apiClient.authenticatedCall { bearer ->
            apiClient.api.checkInCita(bearer, id, CheckInRequest(kilometrajeIngreso))
        }

    suspend fun getHorarios(tallerId: String): ApiResult<List<HorarioDto>> =
        apiClient.authenticatedCall { bearer -> apiClient.api.getHorarios(bearer, tallerId) }

    suspend fun replaceHorarios(
        tallerId: String,
        horarios: List<HorarioDto>,
    ): ApiResult<List<HorarioDto>> = apiClient.authenticatedCall { bearer ->
        apiClient.api.replaceHorarios(bearer, tallerId, ReplaceHorariosRequest(horarios))
    }
}
