package com.zoltex.dexlicious.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.zoltex.dexlicious.data.AccentColor

class Palette(
    val bg: Color,
    val surface1: Color,
    val surface2: Color,
    val card: Color,
    val line: Color,
    val ink: Color,
    val muted: Color,
    val accent: Color,
    val danger: Color,
    val dangerLine: Color,
    val dark: Boolean,
) {
    companion object {
        fun of(accent: AccentColor, dark: Boolean): Palette = if (dark) {
            Palette(
                bg = Color(0xFF13100E),
                surface1 = Color(0xFF1D1916),
                surface2 = Color(0xFF28221E),
                card = Color(0xFF231D19),
                line = Color(0xFF362E28),
                ink = Color(0xFFF6EFE9),
                muted = Color(0xFFA39890),
                accent = Color(accent.dark),
                danger = Color(0xFFFF8A80),
                dangerLine = Color(0xFF4A2A28),
                dark = true,
            )
        } else {
            Palette(
                bg = Color(0xFFFBF6F1),
                surface1 = Color(0xFFFFFFFF),
                surface2 = Color(0xFFF1E8E0),
                card = Color(0xFFF4ECE5),
                line = Color(0xFFE6DAD0),
                ink = Color(0xFF2A1F18),
                muted = Color(0xFF7E7168),
                accent = Color(accent.light),
                danger = Color(0xFFC62828),
                dangerLine = Color(0xFFF1C9C5),
                dark = false,
            )
        }
    }
}

object Tokens {
    var palette by mutableStateOf(Palette.of(AccentColor.APRICOT, dark = true))

    val Bg get() = palette.bg
    val Surface1 get() = palette.surface1
    val Surface2 get() = palette.surface2
    val Card get() = palette.card
    val Line get() = palette.line
    val Ink get() = palette.ink
    val Muted get() = palette.muted
    val Accent get() = palette.accent
    val AccentInk = Color(0xFF1E130B)
    val Danger get() = palette.danger
    val DangerLine get() = palette.dangerLine
    val BannerStar get() = lerp(palette.accent, Color.Black, 0.45f)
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
