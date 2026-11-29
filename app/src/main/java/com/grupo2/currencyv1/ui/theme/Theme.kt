package com.grupo2.currencyv1.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

/**
 * Solo modo claro, con los tres colores de la marca. No usa colores dinámicos del sistema
 * (Material You) para que la app se vea igual en todos los teléfonos.
 */
private val LightColors = lightColorScheme(
    primary = Brown,
    onPrimary = Cream,
    primaryContainer = CardTone,
    onPrimaryContainer = Brown,
    secondary = Brown,
    onSecondary = Cream,
    secondaryContainer = Brown,        // chips y selectores seleccionados
    onSecondaryContainer = Cream,
    tertiary = Red,
    onTertiary = Cream,
    tertiaryContainer = Red,
    onTertiaryContainer = Cream,
    background = Cream,
    onBackground = Brown,
    surface = Cream,
    onSurface = Brown,
    surfaceVariant = CardTone,
    onSurfaceVariant = Muted,
    surfaceTint = Brown,
    inverseSurface = Brown,
    inverseOnSurface = Cream,
    inversePrimary = Cream,
    error = ErrorRed,
    onError = Cream,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed,
    outline = OutlineTone,
    outlineVariant = OutlineSoft,
    scrim = Brown,
    surfaceBright = Cream,
    surfaceDim = CardTone,
    surfaceContainerLowest = CreamLight,
    surfaceContainerLow = Cream,
    surfaceContainer = Cream,          // barra de navegación
    surfaceContainerHigh = CreamLight, // diálogos
    surfaceContainerHighest = CardTone // tarjetas
)

/** Formas más redondeadas: tarjetas de 20 dp y diálogos de 28 dp. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CurrencyV1Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
