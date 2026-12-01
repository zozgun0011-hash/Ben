package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GizliLightColorScheme = lightColorScheme(
    primary = ElectricViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = DeepPlumInk,
    secondary = NeonFuchsia,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF831843),
    tertiary = WarmPeachAccent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEDD5),
    onTertiaryContainer = Color(0xFF7C2D12),
    background = LavenderCanvasTop,
    onBackground = DeepPlumInk,
    surface = FrostWhiteCard,
    onSurface = DeepPlumInk,
    surfaceVariant = SoftLilacSurface,
    onSurfaceVariant = SoftPlumMuted,
    outline = LilacBorder,
    outlineVariant = Color(0xFFF1E6FD),
    error = CrimsonAlert,
    onError = Color.White
)

private val GizliDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF1F093D),
    primaryContainer = Color(0xFF4C1D95),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = RoseGlow,
    onSecondary = Color(0xFF4A0429),
    secondaryContainer = Color(0xFF831843),
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = WarmPeachAccent,
    onTertiary = Color(0xFF431407),
    background = DarkSecretBg,
    onBackground = DarkLilacText,
    surface = DarkSecretSurface,
    onSurface = DarkLilacText,
    surfaceVariant = DarkSecretSurfaceHigh,
    onSurfaceVariant = DarkMutedLavender,
    outline = Color(0xFF482E73),
    outlineVariant = Color(0xFF331F54),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519)
)

val GizliShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun GizliTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GizliDarkColorScheme else GizliLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = GizliShapes,
        content = content
    )
}
