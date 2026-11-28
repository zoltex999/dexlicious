package com.zoltex.dexlicious.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.zoltex.dexlicious.R

val Rubik = FontFamily(
    Font(R.font.rubik_regular, FontWeight.Normal),
    Font(R.font.rubik_medium, FontWeight.Medium),
    Font(R.font.rubik_semibold, FontWeight.SemiBold),
    Font(R.font.rubik_bold, FontWeight.Bold),
    Font(R.font.rubik_extrabold, FontWeight.ExtraBold),
)

object Type {
    private val base = TextStyle(fontFamily = Rubik, color = Tokens.Ink)

    val ScreenTitle = base.copy(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp, letterSpacing = (-0.01).em)
    val ProductName = base.copy(fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 25.sp, letterSpacing = (-0.01).em)
    val Header = base.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold)
    val Heading = base.copy(fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
    val Body = base.copy(fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp)
    val BodySmall = base.copy(fontSize = 13.sp, fontWeight = FontWeight.Normal, lineHeight = 18.sp)
    val Label = base.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Tokens.Muted)
    val Toggle = base.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    val Button = base.copy(fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
    val CardName = base.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
    val Dex = base.copy(fontWeight = FontWeight.ExtraBold, color = Tokens.Accent, fontFeatureSettings = "tnum")
    val Medal = Dex.copy(fontSize = 64.sp, lineHeight = 64.sp)
}
