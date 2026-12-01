package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Brand Palette — Lilac, Lavender, Orchid Purple, Fuchsia, Rose, Deep Plum Ink
val DeepPlumInk = Color(0xFF23113A)
val SoftPlumMuted = Color(0xFF6B5387)
val LavenderCanvasTop = Color(0xFFFAF5FF)
val LavenderCanvasMid = Color(0xFFF3E8FF)
val BlushCanvasBottom = Color(0xFFFDF2F8)
val FrostWhiteCard = Color(0xFFFCFAFF)
val SoftLilacSurface = Color(0xFFF6EEFF)
val LilacBorder = Color(0xFFE7D7FA)

val ElectricViolet = Color(0xFF7C3AED)
val OrchidPurple = Color(0xFF9333EA)
val NeonFuchsia = Color(0xFFEC4899)
val RoseGlow = Color(0xFFF472B6)
val WarmPeachAccent = Color(0xFFFB923C)
val DiamondCyan = Color(0xFF38BDF8)
val GoldCrown = Color(0xFFF59E0B)
val EmeraldLive = Color(0xFF10B981)
val CrimsonAlert = Color(0xFFE11D48)

// Dark Theme Tokens (Dark Secret / Midnight)
val DarkSecretBg = Color(0xFF120822)
val DarkSecretSurface = Color(0xFF1D1033)
val DarkSecretSurfaceHigh = Color(0xFF2A1847)
val DarkLilacText = Color(0xFFF5EEFF)
val DarkMutedLavender = Color(0xFFBBA7D6)

data class ProfileThemeSpec(
    val id: String,
    val label: String,
    val emoji: String,
    val gradientColors: List<Color>,
    val accentColor: Color,
    val isDark: Boolean = false
)

val GizliProfileThemes = listOf(
    ProfileThemeSpec("purple_dream", "Purple Dream", "💜", listOf(Color(0xFF7C3AED), Color(0xFFC084FC), Color(0xFFF472B6)), ElectricViolet),
    ProfileThemeSpec("pink_glow", "Pink Glow", "🌸", listOf(Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFFFB923C)), NeonFuchsia),
    ProfileThemeSpec("dark_secret", "Dark Secret", "🖤", listOf(Color(0xFF1A0B2E), Color(0xFF4C1D95), Color(0xFF701A75)), Color(0xFFC084FC), isDark = true),
    ProfileThemeSpec("midnight", "Midnight", "🌙", listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF6D28D9)), Color(0xFF818CF8), isDark = true),
    ProfileThemeSpec("diamond", "Diamond", "💎", listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFE879F9)), DiamondCyan),
    ProfileThemeSpec("neon", "Neon", "⚡", listOf(Color(0xFFD946EF), Color(0xFF7C3AED), Color(0xFF06B6D4)), Color(0xFFD946EF)),
    ProfileThemeSpec("royal", "Royal", "👑", listOf(Color(0xFF4C1D95), Color(0xFF7E22CE), Color(0xFFF59E0B)), GoldCrown),
    ProfileThemeSpec("lavender", "Lavender", "🫧", listOf(Color(0xFFA78BFA), Color(0xFFD8B4FE), Color(0xFFFBCFE8)), Color(0xFF8B5CF6)),
    ProfileThemeSpec("cyber", "Cyber", "🔮", listOf(Color(0xFF1E1B4B), Color(0xFFEC4899), Color(0xFF22D3EE)), Color(0xFF22D3EE), isDark = true)
)

fun findProfileTheme(id: String): ProfileThemeSpec =
    GizliProfileThemes.firstOrNull { it.id == id } ?: GizliProfileThemes.first()

object GizliBrushes {
    val screenBackground = Brush.verticalGradient(
        colors = listOf(LavenderCanvasTop, LavenderCanvasMid, BlushCanvasBottom)
    )
    val primaryNeon = Brush.horizontalGradient(
        colors = listOf(ElectricViolet, OrchidPurple, NeonFuchsia)
    )
    val softAccent = Brush.horizontalGradient(
        colors = listOf(Color(0xFF8B5CF6), Color(0xFFEC4899), WarmPeachAccent)
    )
    val vipDiamond = Brush.linearGradient(
        colors = listOf(Color(0xFF3B0764), Color(0xFF7C3AED), Color(0xFFEC4899))
    )
    val storyRing = Brush.sweepGradient(
        colors = listOf(ElectricViolet, NeonFuchsia, WarmPeachAccent, Color(0xFFA855F7), ElectricViolet)
    )
    val anonBadge = Brush.horizontalGradient(
        colors = listOf(Color(0xFF4C1D95), Color(0xFF9333EA))
    )
    val glassCardTint = Brush.verticalGradient(
        colors = listOf(Color(0xF5FFFFFF), Color(0xE8F8F1FF))
    )
}
