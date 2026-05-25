package com.anlarsinsoftware.deliverytrackingapp.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Violet700,
    onPrimary = PureWhite,
    secondary = Indigo500,
    onSecondary = PureWhite,
    tertiary = Mint500,
    onTertiary = PureWhite,
    background = Cloud100,
    onBackground = Slate950,
    surface = PureWhite,
    onSurface = Slate950,
    surfaceVariant = Color(0xFFF0ECFB),
    onSurfaceVariant = Slate600,
    outline = Slate300,
    error = Coral400
)

private val DarkColors = darkColorScheme(
    primary = Violet500,
    onPrimary = PureWhite,
    secondary = Sky300,
    onSecondary = Slate950,
    tertiary = Mint500,
    onTertiary = Slate950,
    background = Slate950,
    onBackground = Cloud100,
    surface = Slate800,
    onSurface = Cloud100,
    surfaceVariant = Color(0xFF3B3650),
    onSurfaceVariant = Slate300,
    outline = Color(0xFF5C5770),
    error = Coral400
)

@Composable
fun DeliveryTrackingAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = DeliveryTrackingTypography,
        content = content
    )
}
