package com.example.aceiterosready.presentation.navigation

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aceiterosready.data.model.UserDto
import com.example.aceiterosready.di.appViewModel
import com.example.aceiterosready.ui.theme.AppIcons
import com.example.aceiterosready.ui.theme.BrandLockup
import com.example.aceiterosready.presentation.admin.AdminUsuariosScreen
import com.example.aceiterosready.presentation.admin.RefaccionFormScreen
import com.example.aceiterosready.presentation.admin.RefaccionesAdminScreen
import com.example.aceiterosready.presentation.admin.ServicioFormScreen
import com.example.aceiterosready.presentation.admin.ServiciosAdminScreen
import com.example.aceiterosready.presentation.admin.UsuarioFormScreen
import com.example.aceiterosready.presentation.almacen.InventarioScreen
import com.example.aceiterosready.presentation.almacen.MovimientosScreen
import com.example.aceiterosready.presentation.almacen.RefaccionDetalleScreen
import com.example.aceiterosready.presentation.citas.CitaDetalleScreen
import com.example.aceiterosready.presentation.citas.CitaFormScreen
import com.example.aceiterosready.presentation.citas.CitasScreen
import com.example.aceiterosready.presentation.citas.HorariosTallerScreen
import com.example.aceiterosready.presentation.cliente.FacturaDetalleScreen
import com.example.aceiterosready.presentation.cliente.FacturasScreen
import com.example.aceiterosready.presentation.cliente.MiOrdenDetalleScreen
import com.example.aceiterosready.presentation.cliente.MiVehiculoDetalleScreen
import com.example.aceiterosready.presentation.cliente.MisOrdenesScreen
import com.example.aceiterosready.presentation.cliente.MisVehiculosScreen
import com.example.aceiterosready.presentation.common.ConfirmDialog
import com.example.aceiterosready.presentation.common.LocalOpenDrawer
import com.example.aceiterosready.presentation.common.Roles
import com.example.aceiterosready.presentation.home.HomeScreen
import com.example.aceiterosready.presentation.mecanico.MecanicoOrdenesScreen
import com.example.aceiterosready.presentation.mecanico.OrdenTrabajoScreen
import com.example.aceiterosready.presentation.notificaciones.NotificacionesScreen
import com.example.aceiterosready.presentation.notificaciones.NotificacionesViewModel
import com.example.aceiterosready.presentation.perfil.PerfilScreen
import com.example.aceiterosready.presentation.recepcion.ClienteFormScreen
import com.example.aceiterosready.presentation.recepcion.ClientesScreen
import com.example.aceiterosready.presentation.recepcion.OrdenDetalleScreen
import com.example.aceiterosready.presentation.recepcion.OrdenFormScreen
import com.example.aceiterosready.presentation.recepcion.OrdenesScreen
import com.example.aceiterosready.presentation.recepcion.VehiculoFormScreen
import com.example.aceiterosready.presentation.recepcion.VehiculosScreen
import com.example.aceiterosready.presentation.cancelaciones.SolicitudesCancelacionScreen
import com.example.aceiterosready.presentation.seguimiento.SeguimientoScreen
import com.example.aceiterosready.presentation.ventas.NuevaVentaScreen
import com.example.aceiterosready.presentation.ventas.VentaDetalleScreen
import com.example.aceiterosready.presentation.ventas.VentasScreen
import com.example.aceiterosready.presentation.talleres.TallerDetalleScreen
import com.example.aceiterosready.presentation.common.nombreCompleto
import kotlinx.coroutines.launch

data class MenuItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon,
)

private fun menuFor(user: UserDto): List<MenuItem> = when (user.rol) {
    Roles.ADMINISTRADOR -> listOf(
        MenuItem(Routes.ADMIN_USUARIOS, "Usuarios", AppIcons.usuarios, AppIcons.usuariosActive),
        MenuItem(Routes.ADMIN_SERVICIOS, "Servicios", AppIcons.servicios, AppIcons.serviciosActive),
        MenuItem(Routes.ADMIN_REFACCIONES, "Refacciones", AppIcons.refacciones, AppIcons.refaccionesActive),
        MenuItem(Routes.CITAS, "Citas", AppIcons.citas, AppIcons.citasActive),
        MenuItem(Routes.ADMIN_HORARIOS, "Horarios", AppIcons.horarios, AppIcons.horariosActive),
        MenuItem(Routes.VENTAS, "Ventas", AppIcons.facturas, AppIcons.facturasActive),
        MenuItem(Routes.CANCELACIONES, "Cancelaciones", AppIcons.cancelaciones, AppIcons.cancelacionesActive),
    )
    Roles.RECEPCIONISTA -> listOf(
        MenuItem(Routes.RECEPCION_CLIENTES, "Clientes", AppIcons.clientes, AppIcons.clientesActive),
        MenuItem(Routes.RECEPCION_VEHICULOS, "Vehículos", AppIcons.vehiculos, AppIcons.vehiculosActive),
        MenuItem(Routes.RECEPCION_ORDENES, "Órdenes", AppIcons.ordenes, AppIcons.ordenesActive),
        MenuItem(Routes.CITAS, "Citas", AppIcons.citas, AppIcons.citasActive),
        MenuItem(Routes.VENTAS, "Ventas", AppIcons.facturas, AppIcons.facturasActive),
        MenuItem(Routes.CANCELACIONES, "Cancelaciones", AppIcons.cancelaciones, AppIcons.cancelacionesActive),
    )
    Roles.MECANICO -> listOf(
        MenuItem(
            Routes.MECANICO_ORDENES,
            "Mis mantenimientos",
            AppIcons.mantenimientos,
            AppIcons.mantenimientosActive,
        ),
    )
    Roles.ALMACENISTA -> listOf(
        MenuItem(Routes.ALMACEN_INVENTARIO, "Inventario", AppIcons.inventario, AppIcons.inventarioActive),
    )
    Roles.CLIENTE -> listOf(
        MenuItem(Routes.CLIENTE_VEHICULOS, "Mis vehículos", AppIcons.vehiculos, AppIcons.vehiculosActive),
        MenuItem(Routes.CLIENTE_ORDENES, "Mis órdenes", AppIcons.ordenes, AppIcons.ordenesActive),
        MenuItem(Routes.CITAS, "Mis citas", AppIcons.citas, AppIcons.citasActive),
        MenuItem(Routes.CLIENTE_FACTURAS, "Mis facturas", AppIcons.facturas, AppIcons.facturasActive),
    )
    else -> emptyList()
}

@Composable
fun MainApp(
    user: UserDto,
    onLogout: () -> Unit,
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val notificacionesVm: NotificacionesViewModel = appViewModel {
        NotificacionesViewModel(it.notificacionesRepository)
    }
    val notificacionesState by notificacionesVm.state.collectAsState()

    LaunchedEffect(Unit) { notificacionesVm.loadUnreadCount() }

    val openDrawer: () -> Unit = {
        scope.launch { drawerState.open() }
    }

    val closeDrawer: () -> Unit = {
        scope.launch { drawerState.close() }
    }

    val items = remember(user.rol) {
        menuFor(user) + MenuItem(
            route = Routes.NOTIFICACIONES,
            label = "Notificaciones",
            icon = AppIcons.notificaciones,
            activeIcon = AppIcons.notificacionesActive,
        )
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val navigateFromMenu: (String) -> Unit = { route ->
        scope.launch { drawerState.close() }
        navController.navigate(route) {
            launchSingleTop = true
            popUpTo(Routes.HOME) { saveState = true }
            restoreState = true
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    BrandLockup(compact = true)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = user.nombreCompleto(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = Roles.label(user.rol),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))

                val drawerColors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                )

                NavigationDrawerItem(
                    label = { Text("Inicio") },
                    selected = currentRoute == Routes.HOME,
                    icon = {
                        Icon(
                            if (currentRoute == Routes.HOME) {
                                AppIcons.inicioActive
                            } else {
                                AppIcons.inicio
                            },
                            contentDescription = null,
                        )
                    },
                    colors = drawerColors,
                    onClick = {
                        navigateFromMenu(Routes.HOME)
                    },
                )

                items.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationDrawerItem(
                        label = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(item.label)
                                if (item.route == Routes.NOTIFICACIONES &&
                                    notificacionesState.unreadCount > 0
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary,
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            text = notificacionesState.unreadCount.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(
                                                horizontal = 6.dp,
                                                vertical = 2.dp,
                                            ),
                                        )
                                    }
                                }
                            }
                        },
                        selected = selected,
                        icon = {
                            Icon(
                                if (selected) item.activeIcon else item.icon,
                                contentDescription = null,
                            )
                        },
                        colors = drawerColors,
                        onClick = { navigateFromMenu(item.route) },
                    )
                }

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("Perfil") },
                    selected = currentRoute == Routes.PERFIL,
                    icon = {
                        Icon(
                            if (currentRoute == Routes.PERFIL) {
                                AppIcons.perfilActive
                            } else {
                                AppIcons.perfil
                            },
                            contentDescription = null,
                        )
                    },
                    colors = drawerColors,
                    onClick = {
                        closeDrawer()
                        navController.navigate(Routes.PERFIL) { launchSingleTop = true }
                    },
                )
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    selected = false,
                    icon = {
                        Icon(
                            AppIcons.logout,
                            contentDescription = null,
                        )
                    },
                    colors = drawerColors,
                    onClick = {
                        closeDrawer()
                        showLogoutDialog = true
                    },
                )
            }
        },
    ) {
        CompositionLocalProvider(LocalOpenDrawer provides openDrawer) {
            AppNavHost(
                navController = navController,
                user = user,
                onLogout = onLogout,
                notificacionesViewModel = notificacionesVm,
            )
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Cerrar sesión",
            text = "¿Deseas salir de tu cuenta?",
            confirmText = "Salir",
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false },
        )
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    user: UserDto,
    onLogout: () -> Unit,
    notificacionesViewModel: NotificacionesViewModel,
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                user = user,
                onNavigate = { route -> navController.navigate(route) },
                onPerfil = { navController.navigate(Routes.PERFIL) },
            )
        }

        composable(Routes.PERFIL) {
            PerfilScreen(
                user = user,
                onBack = { navController.popBackStack() },
                onLogout = onLogout,
            )
        }

        composable(
            route = Routes.ORDEN_SEGUIMIENTO,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            SeguimientoScreen(
                ordenId = entry.arguments?.getString("id").orEmpty(),
                user = user,
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.CANCELACIONES) {
            SolicitudesCancelacionScreen(
                onVerOrden = { id -> navController.navigate(Routes.recepcionOrdenDetalle(id)) },
            )
        }

        composable(Routes.VENTAS) {
            VentasScreen(
                onVer = { id -> navController.navigate(Routes.ventaDetalle(id)) },
                onNueva = { navController.navigate(Routes.VENTA_NUEVA) },
            )
        }

        composable(Routes.VENTA_NUEVA) {
            NuevaVentaScreen(
                user = user,
                onBack = { navController.popBackStack() },
                onCreated = { id ->
                    navController.navigate(Routes.ventaDetalle(id)) {
                        popUpTo(Routes.VENTA_NUEVA) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Routes.VENTA_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            VentaDetalleScreen(
                ventaId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.NOTIFICACIONES) {
            NotificacionesScreen(
                viewModel = notificacionesViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Routes.TALLER_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            TallerDetalleScreen(
                tallerId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }

        // Administración
        composable(Routes.ADMIN_USUARIOS) {
            AdminUsuariosScreen(
                onNuevo = { navController.navigate(Routes.ADMIN_USUARIO_NUEVO) },
                onEditar = { id ->
                    navController.navigate(Routes.adminUsuarioEditar(id))
                },
            )
        }
        composable(Routes.ADMIN_USUARIO_NUEVO) {
            UsuarioFormScreen(
                usuarioId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.ADMIN_USUARIO_EDITAR,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            UsuarioFormScreen(
                usuarioId = entry.arguments?.getString("id"),
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(Routes.ADMIN_SERVICIOS) {
            ServiciosAdminScreen(
                onNuevo = { navController.navigate(Routes.ADMIN_SERVICIO_NUEVO) },
                onEditar = { id ->
                    navController.navigate(Routes.adminServicioEditar(id))
                },
            )
        }
        composable(Routes.ADMIN_SERVICIO_NUEVO) {
            ServicioFormScreen(
                servicioId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.ADMIN_SERVICIO_EDITAR,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            ServicioFormScreen(
                servicioId = entry.arguments?.getString("id"),
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(Routes.ADMIN_REFACCIONES) {
            RefaccionesAdminScreen(
                onNuevo = { navController.navigate(Routes.ADMIN_REFACCION_NUEVO) },
                onEditar = { id ->
                    navController.navigate(Routes.adminRefaccionEditar(id))
                },
            )
        }
        composable(Routes.ADMIN_REFACCION_NUEVO) {
            RefaccionFormScreen(
                refaccionId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.ADMIN_REFACCION_EDITAR,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            RefaccionFormScreen(
                refaccionId = entry.arguments?.getString("id"),
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        // Recepción
        composable(Routes.RECEPCION_CLIENTES) {
            ClientesScreen(
                onNuevo = { navController.navigate(Routes.RECEPCION_CLIENTE_NUEVO) },
                onEditar = { id ->
                    navController.navigate(Routes.recepcionClienteEditar(id))
                },
            )
        }
        composable(Routes.RECEPCION_CLIENTE_NUEVO) {
            ClienteFormScreen(
                clienteId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.RECEPCION_CLIENTE_EDITAR,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            ClienteFormScreen(
                clienteId = entry.arguments?.getString("id"),
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(Routes.RECEPCION_VEHICULOS) {
            VehiculosScreen(
                onNuevo = { navController.navigate(Routes.RECEPCION_VEHICULO_NUEVO) },
                onEditar = { id ->
                    navController.navigate(Routes.recepcionVehiculoEditar(id))
                },
            )
        }
        composable(Routes.RECEPCION_VEHICULO_NUEVO) {
            VehiculoFormScreen(
                vehiculoId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.RECEPCION_VEHICULO_EDITAR,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            VehiculoFormScreen(
                vehiculoId = entry.arguments?.getString("id"),
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }

        composable(Routes.RECEPCION_ORDENES) {
            OrdenesScreen(
                onNueva = { navController.navigate(Routes.RECEPCION_ORDEN_NUEVA) },
                onVer = { id ->
                    navController.navigate(Routes.recepcionOrdenDetalle(id))
                },
            )
        }
        composable(Routes.RECEPCION_ORDEN_NUEVA) {
            OrdenFormScreen(
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.RECEPCION_ORDEN_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            OrdenDetalleScreen(
                ordenId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onSeguimiento = {
                    navController.navigate(
                        Routes.ordenSeguimiento(entry.arguments?.getString("id").orEmpty()),
                    )
                },
                onVerVenta = { ventaId -> navController.navigate(Routes.ventaDetalle(ventaId)) },
            )
        }

        // Mecánico
        composable(Routes.MECANICO_ORDENES) {
            MecanicoOrdenesScreen(
                onVer = { id ->
                    navController.navigate(Routes.mecanicoOrdenTrabajo(id))
                },
            )
        }
        composable(
            route = Routes.MECANICO_ORDEN_TRABAJO,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            OrdenTrabajoScreen(
                ordenId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onSeguimiento = {
                    navController.navigate(
                        Routes.ordenSeguimiento(entry.arguments?.getString("id").orEmpty()),
                    )
                },
            )
        }

        // Cliente
        composable(Routes.CLIENTE_VEHICULOS) {
            MisVehiculosScreen(
                onVer = { id ->
                    navController.navigate(Routes.clienteVehiculoDetalle(id))
                },
            )
        }
        composable(
            route = Routes.CLIENTE_VEHICULO_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            MiVehiculoDetalleScreen(
                vehiculoId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onVerOrden = { ordenId ->
                    navController.navigate(Routes.clienteOrdenDetalle(ordenId))
                },
                onVerFactura = { facturaId ->
                    navController.navigate(Routes.clienteFacturaDetalle(facturaId))
                },
            )
        }
        composable(Routes.CLIENTE_FACTURAS) {
            FacturasScreen(
                onVer = { id -> navController.navigate(Routes.clienteFacturaDetalle(id)) },
            )
        }
        composable(
            route = Routes.CLIENTE_FACTURA_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            FacturaDetalleScreen(
                facturaId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }

        // Citas
        composable(Routes.CITAS) {
            CitasScreen(
                onNueva = { navController.navigate(Routes.CITA_NUEVA) },
                onVer = { id -> navController.navigate(Routes.citaDetalle(id)) },
            )
        }
        composable(Routes.CITA_NUEVA) {
            CitaFormScreen(
                user = user,
                onBack = { navController.popBackStack() },
                onCreada = { id ->
                    navController.navigate(Routes.citaDetalle(id)) {
                        popUpTo(Routes.CITA_NUEVA) { inclusive = true }
                    }
                },
            )
        }
        composable(
            route = Routes.CITA_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            CitaDetalleScreen(
                citaId = entry.arguments?.getString("id").orEmpty(),
                user = user,
                onBack = { navController.popBackStack() },
                onVerOrden = { ordenId ->
                    navController.navigate(
                        if (user.rol == Roles.CLIENTE) {
                            Routes.clienteOrdenDetalle(ordenId)
                        } else {
                            Routes.recepcionOrdenDetalle(ordenId)
                        },
                    )
                },
            )
        }
        composable(Routes.ADMIN_HORARIOS) {
            HorariosTallerScreen(user = user)
        }

        composable(Routes.CLIENTE_ORDENES) {
            MisOrdenesScreen(
                onVer = { id ->
                    navController.navigate(Routes.clienteOrdenDetalle(id))
                },
            )
        }
        composable(
            route = Routes.CLIENTE_ORDEN_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            MiOrdenDetalleScreen(
                ordenId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
                onSeguimiento = {
                    navController.navigate(
                        Routes.ordenSeguimiento(entry.arguments?.getString("id").orEmpty()),
                    )
                },
            )
        }

        // Almacén
        composable(Routes.ALMACEN_INVENTARIO) {
            InventarioScreen(
                onVer = { id ->
                    navController.navigate(Routes.almacenRefaccionDetalle(id))
                },
            )
        }
        composable(
            route = Routes.ALMACEN_REFACCION_DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            RefaccionDetalleScreen(
                refaccionId = id,
                onBack = { navController.popBackStack() },
                onVerMovimientos = {
                    navController.navigate(Routes.almacenMovimientos(id))
                },
            )
        }
        composable(
            route = Routes.ALMACEN_MOVIMIENTOS,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            MovimientosScreen(
                refaccionId = entry.arguments?.getString("id").orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
