package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Quantum Precision Dark Studio Palette
val VoidBlack = Color(0xFF080C16)
val DeepSlate = Color(0xFF0D1426)
val StudioSurface = Color(0xFF121B31)
val StudioElevated = Color(0xFF192440)
val StudioCard = Color(0xFF162038)
val StudioBorder = Color(0xFF263456)
val StudioBorderStrong = Color(0xFF3A4E7A)

// Functional Neon Accents
val QuantumCyan = Color(0xFF00E5FF)
val QuantumCyanSoft = Color(0xFF0A3A4A)
val QuantumAmber = Color(0xFFFFB020)
val QuantumAmberSoft = Color(0xFF3F2C0D)
val QuantumMagenta = Color(0xFFFF4D7D)
val QuantumMagentaSoft = Color(0xFF421728)
val QuantumEmerald = Color(0xFF10E59B)
val QuantumEmeraldSoft = Color(0xFF0D3A2D)
val QuantumViolet = Color(0xFF9B72FF)

// Neutral Text Hierarchy
val TextPrimary = Color(0xFFF1F5FF)
val TextSecondary = Color(0xFF9FB0D0)
val TextMuted = Color(0xFF6B7E9E)

// Palette for user-created objects & widgets
val StudioColorSwatches = listOf(
    "#00E5FF", // Cyan
    "#FFB020", // Amber
    "#FF4D7D", // Magenta
    "#10E59B", // Emerald
    "#9B72FF", // Violet
    "#3B82F6", // Electric Blue
    "#FF7849", // Coral Orange
    "#F8FAFC", // Pure Ice
    "#64748B", // Steel Slate
)

fun parseHexColor(hex: String, fallback: Color = QuantumCyan): Color {
    return try {
        val cleaned = hex.trim()
        Color(android.graphics.Color.parseColor(cleaned))
    } catch (_: Exception) {
        fallback
    }
}
