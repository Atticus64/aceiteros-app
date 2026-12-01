package com.example.aceiterosready.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(name = "Marca · oscuro", showBackground = true, backgroundColor = 0xFF0E1116)
@Composable
private fun BrandDarkPreview() {
    AceiterosReadyTheme(darkTheme = true) {
        BrandSheet()
    }
}

@Preview(name = "Marca · claro", showBackground = true, backgroundColor = 0xFFF4F6F8)
@Composable
private fun BrandLightPreview() {
    AceiterosReadyTheme(darkTheme = false) {
        BrandSheet()
    }
}

@Composable
private fun BrandSheet() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            BrandLockup()
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                BrandMark(size = 64, contentDescription = null)
                BrandMonogram(size = 40, contentDescription = null)
                BrandMarkMono(
                    size = 64,
                    tint = MaterialTheme.colorScheme.onSurface,
                    contentDescription = null,
                )
                BrandMonogramMono(
                    size = 40,
                    tint = MaterialTheme.colorScheme.onSurface,
                    contentDescription = null,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BrandSwatch("primary", MaterialTheme.colorScheme.primary)
                BrandSwatch("secondary", MaterialTheme.colorScheme.secondary)
                BrandSwatch("surface", MaterialTheme.colorScheme.surfaceContainerLow)
                BrandSwatch("success", LocalBrandColors.current.success)
                BrandSwatch("warning", LocalBrandColors.current.warning)
                BrandSwatch("info", LocalBrandColors.current.info)
            }
            Text(
                text = "Aceiteros Ready · taller industrial",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Barlow Condensed para títulos y Barlow para cuerpo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BrandSwatch(label: String, color: Color) {
    Column(
        modifier = Modifier.size(width = 64.dp, height = 72.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(color, RoundedCornerShape(8.dp)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
