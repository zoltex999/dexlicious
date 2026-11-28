package com.zoltex.dexlicious.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zoltex.dexlicious.R

private fun unbounded(weight: FontWeight) = Font(
    R.font.unbounded,
    weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val Unbounded = FontFamily(
    unbounded(FontWeight.Normal),
    unbounded(FontWeight.Medium),
    unbounded(FontWeight.SemiBold),
    unbounded(FontWeight.Bold),
    unbounded(FontWeight.ExtraBold),
    unbounded(FontWeight.Black),
)

private val Stretched = TextGeometricTransform(scaleX = 1.15f)

object Type {
    private val base get() = TextStyle(fontFamily = Unbounded, color = Tokens.Ink)
    private val display get() = base.copy(fontWeight = FontWeight.Black, textGeometricTransform = Stretched, letterSpacing = (-0.02).em)

    val ScreenTitle get() = display.copy(fontSize = 21.sp, lineHeight = 25.sp)
    val ProductName get() = display.copy(fontSize = 19.sp, lineHeight = 24.sp)
    val Header get() = base.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold)
    val Heading get() = display.copy(fontSize = 15.sp)
    val Body get() = base.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp)
    val BodySmall get() = base.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal, lineHeight = 18.sp)
    val Label get() = base.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Tokens.Muted)
    val Toggle get() = base.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    val Button get() = display.copy(fontSize = 13.sp, letterSpacing = 0.em)
    val CardName get() = base.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
    val Dex get() = display.copy(color = Tokens.Accent, fontFeatureSettings = "tnum", letterSpacing = 0.em)
    val Medal get() = Dex.copy(fontSize = 56.sp, lineHeight = 60.sp)
}
