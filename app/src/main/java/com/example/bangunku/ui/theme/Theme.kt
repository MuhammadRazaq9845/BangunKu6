package com.example.bangunku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val BangunKuLightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    error = Error,
    onError = OnError,
)

@Composable
fun BangunKuTheme(
    darkTheme: Boolean = false, // Light theme cukup sesuai instruksi
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = BangunKuLightColorScheme,
        typography = Typography,
        content = content,
    )
}
