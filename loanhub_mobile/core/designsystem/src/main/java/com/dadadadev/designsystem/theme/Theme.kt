package com.dadadadev.designsystem.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = DeepBackground,
    primaryContainer = ForestGreenPrimaryVariant,
    onPrimaryContainer = DeepBackground,

    secondary = SoftEmeraldSecondary,
    onSecondary = OnSurfaceWarm,
    secondaryContainer = SurfaceTonal,
    onSecondaryContainer = OnSurfaceWarm,

    tertiary = PaleSageTertiary,
    onTertiary = OnSurfaceWarm,
    tertiaryContainer = SurfaceTonal.copy(alpha = 0.95f),
    onTertiaryContainer = OnSurfaceWarm,

    background = DeepBackground,
    onBackground = OnSurfaceWarm,

    surface = ElevatedSurface,
    onSurface = OnSurfaceWarm,
    surfaceVariant = SurfaceTonal,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceTint = ForestGreenPrimary,

    outline = OnSurfaceMuted.copy(alpha = 0.5f),
    outlineVariant = SurfaceTonal.copy(alpha = 0.92f),

    inverseSurface = OnSurfaceWarm,
    inverseOnSurface = DeepBackground,
    inversePrimary = LightPrimary,

    error = SoftWarmError,
    onError = DeepBackground,
    errorContainer = SoftWarmError.copy(alpha = 0.24f),
    onErrorContainer = OnSurfaceWarm,
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnBackground,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = LightOnBackground,

    secondary = SoftEmeraldSecondary,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightOnBackground,

    tertiary = PaleSageTertiary,
    onTertiary = LightOnBackground,
    tertiaryContainer = LightSurfaceVariant,
    onTertiaryContainer = LightOnBackground,

    background = LightBackground,
    onBackground = LightOnBackground,

    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = ForestGreenPrimaryVariant,
    surfaceTint = LightPrimary,

    outline = ForestGreenPrimaryVariant.copy(alpha = 0.45f),
    outlineVariant = LightSurfaceVariant.copy(alpha = 0.9f),

    error = SoftWarmError,
    onError = androidx.compose.ui.graphics.Color.White,
    errorContainer = SoftWarmError.copy(alpha = 0.2f),
    onErrorContainer = LightOnBackground,
)

@Composable
fun LoanHubTheme(
    darkTheme: Boolean = true, // isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
