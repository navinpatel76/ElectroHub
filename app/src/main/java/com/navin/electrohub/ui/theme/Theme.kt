package com.navin.electrohub.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val ElectroHubLightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = OnPrimary,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF4C3D99),
    secondary = BrandSecondary,
    onSecondary = OnPrimary,
    secondaryContainer = Color(0xFFFFE8E0),
    onSecondaryContainer = Color(0xFF7C2D12),
    tertiary = InStockGreen,
    onTertiary = OnPrimary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerHigh = SurfaceContainerHigh,
    outline = Divider,
    outlineVariant = Color(0xFFE8E4F5),
    error = DiscountRed,
    onError = OnPrimary,
)

@Composable
fun ElectroHubTheme(
    content: @Composable () -> Unit,
) {
    val colorScheme = ElectroHubLightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BrandPrimary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ElectroHubShapes,
        content = content,
    )
}
