package com.puntual.agenda.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PuntualColorScheme = lightColorScheme(
    primary = DeepBlue,
    onPrimary = White,
    primaryContainer = PaleBlue,
    onPrimaryContainer = DarkBlue,
    secondary = DeepBlue,
    onSecondary = White,
    secondaryContainer = PaleBlue,
    onSecondaryContainer = DarkBlue,
    // En Puntual, "terciario" es el verde de éxito.
    tertiary = SuccessGreen,
    onTertiary = White,
    tertiaryContainer = PaleGreen,
    onTertiaryContainer = DarkGreen,
    error = AlertRed,
    onError = White,
    errorContainer = PaleRed,
    onErrorContainer = DarkRed,
    background = OffWhite,
    onBackground = InkText,
    surface = White,
    onSurface = InkText,
    surfaceVariant = MediumGray,
    onSurfaceVariant = SecondaryText,
    surfaceTint = DeepBlue,
    surfaceBright = White,
    surfaceDim = MediumGray,
    surfaceContainerLowest = White,
    surfaceContainerLow = OffWhite,
    surfaceContainer = LightGray,
    surfaceContainerHigh = LightGray,
    surfaceContainerHighest = MediumGray,
    outline = Border,
    outlineVariant = SoftBorder,
)

/**
 * Tema de la app. Siempre claro y sin colores dinámicos (Material You),
 * para que se vea igual en todos los teléfonos y con buen contraste.
 */
@Composable
fun PuntualTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PuntualColorScheme,
        typography = PuntualTypography,
        content = content,
    )
}
