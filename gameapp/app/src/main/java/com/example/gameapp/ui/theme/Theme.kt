package com.example.gameapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val WebGameHubColorScheme = lightColorScheme(
    primary = VioletButton,
    onPrimary = Color.White,
    primaryContainer = VioletSoft,
    onPrimaryContainer = IndigoDeep,
    secondary = IndigoPrimary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3DFFF),
    onSecondaryContainer = IndigoDeep,
    tertiary = FeatureCheckBlue,
    onTertiary = Color.White,
    background = SurfaceLight,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFECEEF6),
    onSurfaceVariant = TextSecondary,
    outline = DividerLight,
    error = WarningRed,
    onError = Color.White
)

@Composable
fun GameappTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WebGameHubColorScheme,
        typography = Typography,
        content = content
    )
}
