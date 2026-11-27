package com.example.proyectocircuitkiosk.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PcbDarkSlate = Color(0xFF0F172A)     // Encabezados y barra superior
val PcbEmerald = Color(0xFF059669)       // Acentos principales y confirmaciones
val PcbGoldPad = Color(0xFFD97706)       // Botones de acción / agregar a BOM
val PcbBackground = Color(0xFFF1F5F9)    // Fondo limpio de laboratorio
val PcbCardSurface = Color(0xFFFFFFFF)   // Tarjetas de componentes
val PcbSpecBadge = Color(0xFFE0F2FE)     // Etiqueta de especificaciones técnicas
val PcbSpecText = Color(0xFF0369A1)

private val KioskColorScheme = lightColorScheme(
    primary = PcbDarkSlate,
    onPrimary = Color.White,
    secondary = PcbEmerald,
    onSecondary = Color.White,
    tertiary = PcbGoldPad,
    background = PcbBackground,
    surface = PcbCardSurface,
    onSurface = Color(0xFF1E293B)
)

@Composable
fun ProyectoCircuitKioskTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KioskColorScheme,
        typography = Typography,
        content = content
    )
}