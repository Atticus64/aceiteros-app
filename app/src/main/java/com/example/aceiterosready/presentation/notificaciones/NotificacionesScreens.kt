package com.example.aceiterosready.presentation.notificaciones

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aceiterosready.data.model.NotificacionDto
import com.example.aceiterosready.presentation.common.AppCard
import com.example.aceiterosready.presentation.common.InlineMessage
import com.example.aceiterosready.presentation.common.ListState
import com.example.aceiterosready.presentation.common.ScreenScaffold
import com.example.aceiterosready.presentation.common.formatFecha

@Composable
fun NotificacionesScreen(
    viewModel: NotificacionesViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    ScreenScaffold(
        title = "Notificaciones",
        onBack = onBack,
        actions = {
            IconButton(onClick = viewModel::load) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text(
                    text = if (state.unreadCount > 0) {
                        val count = state.unreadCount
                        "$count sin leer"
                    } else {
                        "Todas leídas"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                TextButton(
                    onClick = viewModel::marcarTodas,
                    enabled = state.unreadCount > 0,
                ) {
                    Text("Marcar todas como leídas")
                }
            }

            InlineMessage(state.message)
            InlineMessage(state.error, isError = true)

            ListState(
                loading = state.loading,
                error = state.error,
                isEmpty = state.items.isEmpty(),
                onRetry = viewModel::load,
                emptyTitle = "Sin notificaciones",
                emptyMessage = "Aquí verás avisos de órdenes e inventario.",
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(state.items, key = { it.id }) { notificacion ->
                        NotificacionCard(
                            notificacion = notificacion,
                            onMarcarLeida = { viewModel.marcarLeida(notificacion) },
                        )
                    }
                    if (state.hasMore || state.loadingMore) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = viewModel::loadMore,
                                enabled = !state.loadingMore,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (state.loadingMore) "Cargando…" else "Cargar más")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificacionCard(
    notificacion: NotificacionDto,
    onMarcarLeida: () -> Unit,
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            if (!notificacion.leida) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                bottomStart = 12.dp,
                            ),
                        ),
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = if (notificacion.leida) 16.dp else 13.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = notificacion.titulo,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                    )
                    notificacion.createdAt?.let {
                        Text(
                            text = formatFecha(it),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                Text(
                    text = notificacion.mensaje,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = notificacion.tipo,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!notificacion.leida) {
                    TextButton(onClick = onMarcarLeida) {
                        Text("Marcar como leída")
                    }
                }
            }
        }
    }
}
