package com.example.aceiterosready.presentation.notificaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.NotificacionDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.NotificacionesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificacionesState(
    val loading: Boolean = true,
    val items: List<NotificacionDto> = emptyList(),
    val unreadCount: Int = 0,
    val page: Int = 1,
    val hasMore: Boolean = false,
    val loadingMore: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

class NotificacionesViewModel(
    private val repository: NotificacionesRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificacionesState())
    val state: StateFlow<NotificacionesState> = _state.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.list(page = 1)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loading = false,
                        items = result.data.items,
                        page = result.data.meta?.page ?: 1,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update {
                    it.copy(loading = false, error = result.userMessage())
                }
            }
            loadUnreadCount()
        }
    }

    fun loadUnreadCount() {
        viewModelScope.launch {
            when (val result = repository.unreadCount()) {
                is ApiResult.Success -> _state.update {
                    it.copy(unreadCount = result.data.count)
                }
                else -> Unit
            }
        }
    }

    fun loadMore() {
        val current = _state.value
        if (!current.hasMore || current.loadingMore) return
        viewModelScope.launch {
            _state.update { it.copy(loadingMore = true) }
            when (val result = repository.list(page = current.page + 1)) {
                is ApiResult.Success -> _state.update {
                    it.copy(
                        loadingMore = false,
                        items = it.items + result.data.items,
                        page = result.data.meta?.page ?: it.page,
                        hasMore = result.data.hasMore,
                    )
                }
                else -> _state.update {
                    it.copy(loadingMore = false, error = result.userMessage())
                }
            }
        }
    }

    fun marcarLeida(item: NotificacionDto) {
        if (item.leida) return
        viewModelScope.launch {
            when (val result = repository.markRead(item.id)) {
                is ApiResult.Success -> _state.update { state ->
                    state.copy(
                        items = state.items.map {
                            if (it.id == item.id) result.data else it
                        },
                        unreadCount = (state.unreadCount - 1).coerceAtLeast(0),
                    )
                }
                else -> _state.update { it.copy(error = result.userMessage()) }
            }
        }
    }

    fun marcarTodas() {
        viewModelScope.launch {
            when (val result = repository.markAllRead()) {
                is ApiResult.Success -> {
                    _state.update { state ->
                        state.copy(
                            items = state.items.map { it.copy(leida = true) },
                            unreadCount = 0,
                            message = "${result.data.updated} notificaciones marcadas como leídas.",
                            error = null,
                        )
                    }
                }
                else -> _state.update { it.copy(error = result.userMessage()) }
            }
        }
    }

    fun clearMessage() = _state.update { it.copy(message = null, error = null) }
}
