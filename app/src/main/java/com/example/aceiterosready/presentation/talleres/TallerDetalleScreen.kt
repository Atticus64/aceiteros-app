package com.example.aceiterosready.presentation.talleres

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import com.example.aceiterosready.presentation.common.AppCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aceiterosready.data.model.TallerDto
import com.example.aceiterosready.data.network.ApiResult
import com.example.aceiterosready.data.network.userMessage
import com.example.aceiterosready.data.repository.CatalogRepository
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.presentation.common.ErrorState
import com.example.aceiterosready.presentation.common.InfoRow
import com.example.aceiterosready.presentation.common.LoadingState
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.formatFecha
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TallerDetalleState(
    val loading: Boolean = true,
    val taller: TallerDto? = null,
    val error: String? = null,
)

class TallerDetalleViewModel(
    private val catalogRepository: CatalogRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(TallerDetalleState())
    val state: StateFlow<TallerDetalleState> = _state.asStateFlow()

    private var tallerId: String? = null

    fun load(id: String) {
        tallerId = id
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = catalogRepository.getTaller(id)) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, taller = result.data)
                }
                else -> _state.update {
                    it.copy(loading = false, error = result.userMessage())
                }
            }
        }
    }

    fun refresh() {
        tallerId?.let(::load)
    }
}

@Composable
fun TallerDetalleScreen(
    tallerId: String,
    onBack: () -> Unit,
) {
    val vm: TallerDetalleViewModel = appViewModel {
        TallerDetalleViewModel(it.catalogRepository)
    }
    val state by vm.state.collectAsState()

    LaunchedEffect(tallerId) { vm.load(tallerId) }

    ScreenScaffold(
        title = "Mi taller",
        onBack = onBack,
        actions = {
            IconButton(onClick = vm::refresh) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        val taller = state.taller
        when {
            state.loading && taller == null -> LoadingState(Modifier.padding(padding))
            taller == null -> ErrorState(
                message = state.error ?: "No se pudo cargar el taller.",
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
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = taller.nombre,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        InfoRow("Dirección", taller.direccion)
                        InfoRow("Teléfono", taller.telefono)
                        InfoRow("Estado", if (taller.activo) "Activo" else "Inactivo")
                        InfoRow("Alta", formatFecha(taller.createdAt))
                    }
                }
            }
        }
    }
}
