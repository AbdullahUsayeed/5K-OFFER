package com.usayeedautomotives.carlauncher.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

internal object CarThemeTokens {
	var darkMode by mutableStateOf(true)
}

// ── Backgrounds ──────────────────────────────────────────────────────────────
private val DarkBackgroundDeep = Color(0xFF121212)
private val LightBackgroundDeep = Color(0xFFF2F5F9)

private val DarkBackgroundSurface = Color(0xFF1A1A1A)
private val LightBackgroundSurface = Color(0xFFFFFFFF)

private val DarkCardBackground = Color(0xFF232323)
private val LightCardBackground = Color(0xFFF6F9FE)

private val DarkCardBorder = Color(0x40FFFFFF)
private val LightCardBorder = Color(0x170D1F32)

private val DarkControlBackground = Color(0xFF1F1F22)
private val LightControlBackground = Color(0xFFDCE5EF)

private val DarkSurfaceOverlay = Color(0xFF2F2F33)
private val LightSurfaceOverlay = Color(0xFFECF4FF)

// ── Accent colours ───────────────────────────────────────────────────────────
val AccentBlue   = Color(0xFF2F80FF)
val AccentTeal   = Color(0xFF22C55E)
val AccentAmber  = Color(0xFFFF8A00)
val AccentPurple = Color(0xFF5B6472)

// ── Text ─────────────────────────────────────────────────────────────────────
private val DarkTextPrimary = Color(0xFFFFFFFF)
private val LightTextPrimary = Color(0xFF172A3F)

private val DarkTextSecondary = Color(0xFFE6E6E6)
private val LightTextSecondary = Color(0xFF556A84)

private val DarkTextMuted = Color(0xFFB5B5B5)
private val LightTextMuted = Color(0xFF7A8EA3)

// ── Status ───────────────────────────────────────────────────────────────────
val StatusGreen  = Color(0xFF39FF14)
val StatusRed    = Color(0xFFFF3B5C)
val StatusOrange = Color(0xFFFF8A00)

// ── Map colours ──────────────────────────────────────────────────────────────
private val DarkMapBackground = Color(0xFF191919)
private val LightMapBackground = Color(0xFFE6EEF6)

private val DarkMapRoadMajor = Color(0xFF4A4A4A)
private val LightMapRoadMajor = Color(0xFF5574A2)

private val DarkMapRoadMinor = Color(0xFF2F2F2F)
private val LightMapRoadMinor = Color(0xFF8EA7C6)

private val DarkMapGrid = Color(0x0AFFFFFF)
private val LightMapGrid = Color(0x12000000)

val BackgroundDeep: Color
	get() = if (CarThemeTokens.darkMode) DarkBackgroundDeep else LightBackgroundDeep

val BackgroundSurface: Color
	get() = if (CarThemeTokens.darkMode) DarkBackgroundSurface else LightBackgroundSurface

val CardBackground: Color
	get() = if (CarThemeTokens.darkMode) DarkCardBackground else LightCardBackground

val CardBorder: Color
	get() = if (CarThemeTokens.darkMode) DarkCardBorder else LightCardBorder

val TextPrimary: Color
	get() = if (CarThemeTokens.darkMode) DarkTextPrimary else LightTextPrimary

val TextSecondary: Color
	get() = if (CarThemeTokens.darkMode) DarkTextSecondary else LightTextSecondary

val TextMuted: Color
	get() = if (CarThemeTokens.darkMode) DarkTextMuted else LightTextMuted

val MapBackground: Color
	get() = if (CarThemeTokens.darkMode) DarkMapBackground else LightMapBackground

val MapRoadMajor: Color
	get() = if (CarThemeTokens.darkMode) DarkMapRoadMajor else LightMapRoadMajor

val MapRoadMinor: Color
	get() = if (CarThemeTokens.darkMode) DarkMapRoadMinor else LightMapRoadMinor

val MapGrid: Color
	get() = if (CarThemeTokens.darkMode) DarkMapGrid else LightMapGrid

val ControlBackground: Color
	get() = if (CarThemeTokens.darkMode) DarkControlBackground else LightControlBackground

val SurfaceOverlay: Color
	get() = if (CarThemeTokens.darkMode) DarkSurfaceOverlay else LightSurfaceOverlay
