package com.zoltex.dexlicious.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object Tokens {
    val Bg = Color(0xFF13100E)
    val Surface1 = Color(0xFF1D1916)
    val Surface2 = Color(0xFF28221E)
    val Card = Color(0xFF231D19)
    val Line = Color(0xFF362E28)
    val Ink = Color(0xFFF6EFE9)
    val Muted = Color(0xFFA39890)
    val Accent = Color(0xFFFFAE7A)
    val AccentInk = Color(0xFF1E130B)
    val Danger = Color(0xFFFF8A80)
    val DangerLine = Color(0xFF4A2A28)
    val BannerStar = Color(0xFFB5531B)
    val OverlayButton = Color(0x80000000)
    val OverlayBorder = Color(0x22FFFFFF)
    val Scrim = Color(0x99000000)
    val ModalScrim = Color(0xBB000000)

    const val EMPTY_STAR_ALPHA = 0.45f

    val RadiusCard = 26.dp
    val RadiusButton = 21.dp
    val RadiusToggle = 16.dp
    val RadiusField = 18.dp
    val RadiusSheet = 36.dp
    val RadiusIconButton = 18.dp
    val RadiusThumb = 18.dp

    val ScreenPadding = 16.dp
    val Gap = 12.dp
}

val LocalReduceMotion = staticCompositionLocalOf { false }
