package com.example.aceiterosready.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CarRepair
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Groups2
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CarRepair
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Garage
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Groups2
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aceiterosready.R

/**
 * Colores semánticos que Material 3 no incluye (éxito, advertencia, información).
 * Se exponen con el mismo esquema en toda la app para que los estados no dependan
 * de colores sueltos.
 */
@Immutable
data class BrandColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
)

val DarkBrandColors = BrandColors(
    success = SignalGreen,
    onSuccess = Color(0xFF042018),
    successContainer = Color(0xFF0E3A2C),
    onSuccessContainer = Color(0xFFB9F5DF),
    warning = SignalAmber,
    onWarning = Color(0xFF241A00),
    warningContainer = Color(0xFF3D2E00),
    onWarningContainer = Color(0xFFFFE08A),
    info = SignalBlue,
    onInfo = Color(0xFF04202F),
    infoContainer = Color(0xFF102F45),
    onInfoContainer = Color(0xFFC9E8FF),
)

val LightBrandColors = BrandColors(
    success = Color(0xFF0B6B45),
    onSuccess = Color.White,
    successContainer = Color(0xFFD7F5E9),
    onSuccessContainer = Color(0xFF06402A),
    warning = Color(0xFF8A5A00),
    onWarning = Color.White,
    warningContainer = Color(0xFFFFF1C2),
    onWarningContainer = Color(0xFF5C4300),
    info = Color(0xFF0B5C8A),
    onInfo = Color.White,
    infoContainer = Color(0xFFD8EEFF),
    onInfoContainer = Color(0xFF0B3A5A),
)

val LocalBrandColors = staticCompositionLocalOf { DarkBrandColors }

/** Icono principal de reparación AutoService. */
@Composable
fun BrandMark(
    modifier: Modifier = Modifier,
    size: Int = 40,
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(R.drawable.ic_brand_mark),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size.dp),
    )
}

/** Monograma secundario: bote de aceite. */
@Composable
fun BrandMonogram(
    modifier: Modifier = Modifier,
    size: Int = 24,
    contentDescription: String? = null,
) {
    Image(
        painter = painterResource(R.drawable.ic_brand_monogram),
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size.dp),
    )
}

/** Icono principal monocromo, para fondos con poco contraste o impresión. */
@Composable
fun BrandMarkMono(
    modifier: Modifier = Modifier,
    size: Int = 40,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null,
) {
    Icon(
        painter = painterResource(R.drawable.ic_brand_mark_mono),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size.dp),
    )
}

/** Monograma secundario de un solo color, para tintar sobre cualquier superficie. */
@Composable
fun BrandMonogramMono(
    modifier: Modifier = Modifier,
    size: Int = 24,
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null,
) {
    Icon(
        painter = painterResource(R.drawable.ic_brand_monogram_mono),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(size.dp),
    )
}

/** Lockup horizontal de marca: isotipo + nombre + descriptor. */
@Composable
fun BrandLockup(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    subtitle: String? = null,
    titleSize: TextUnit? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
    ) {
        BrandMark(size = if (compact) 40 else 52, contentDescription = null)
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = if (compact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                },
                fontWeight = FontWeight.Bold,
                fontSize = titleSize ?: TextUnit.Unspecified,
            )
            Text(
                text = subtitle ?: stringResource(R.string.brand_descriptor),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/**
 * Mapa central de iconografía. Mantener aquí los nombres semánticos evita
 * dispersar iconos genéricos por las pantallas y facilita cambiarlos después.
 */
object AppIcons {
    val cancelaciones: ImageVector = Icons.Outlined.Block
    val cancelacionesActive: ImageVector = Icons.Filled.Block

    val inicio: ImageVector = Icons.Outlined.Speed
    val inicioActive: ImageVector = Icons.Filled.Speed

    val usuarios: ImageVector = Icons.Outlined.Groups
    val usuariosActive: ImageVector = Icons.Filled.Groups

    val servicios: ImageVector = Icons.Outlined.CarRepair
    val serviciosActive: ImageVector = Icons.Filled.CarRepair

    val refacciones: ImageVector = Icons.Outlined.Inventory2
    val refaccionesActive: ImageVector = Icons.Filled.Inventory2

    val citas: ImageVector = Icons.Outlined.EventAvailable
    val citasActive: ImageVector = Icons.Filled.EventAvailable

    val horarios: ImageVector = Icons.Outlined.Schedule
    val horariosActive: ImageVector = Icons.Filled.Schedule

    val clientes: ImageVector = Icons.Outlined.Groups2
    val clientesActive: ImageVector = Icons.Filled.Groups2

    val vehiculos: ImageVector = Icons.Outlined.DirectionsCar
    val vehiculosActive: ImageVector = Icons.Filled.DirectionsCar

    val ordenes: ImageVector = Icons.AutoMirrored.Outlined.ReceiptLong
    val ordenesActive: ImageVector = Icons.AutoMirrored.Filled.ReceiptLong

    val mantenimientos: ImageVector = Icons.Outlined.CarRepair
    val mantenimientosActive: ImageVector = Icons.Filled.CarRepair

    val inventario: ImageVector = Icons.Outlined.Inventory2
    val inventarioActive: ImageVector = Icons.Filled.Inventory2

    val facturas: ImageVector = Icons.Outlined.Payments
    val facturasActive: ImageVector = Icons.Filled.Payments

    val taller: ImageVector = Icons.Outlined.Storefront
    val tallerActive: ImageVector = Icons.Filled.Storefront

    val notificaciones: ImageVector = Icons.Outlined.NotificationsNone
    val notificacionesActive: ImageVector = Icons.Filled.Notifications

    val perfil: ImageVector = Icons.Outlined.AccountCircle
    val perfilActive: ImageVector = Icons.Filled.AccountCircle

    val logout: ImageVector = Icons.AutoMirrored.Outlined.Logout
    val logoutActive: ImageVector = Icons.AutoMirrored.Filled.Logout

    val add: ImageVector = Icons.Filled.Add
    val refresh: ImageVector = Icons.Filled.Refresh
    val menu: ImageVector = Icons.Filled.Menu
    val back: ImageVector = Icons.AutoMirrored.Filled.ArrowBack
    val dropdown: ImageVector = Icons.Filled.ArrowDropDown
    val chevron: ImageVector = Icons.Filled.ChevronRight

    val error: ImageVector = Icons.Outlined.ReportProblem
    val empty: ImageVector = Icons.Outlined.Garage
    val searchEmpty: ImageVector = Icons.Outlined.SearchOff
}
