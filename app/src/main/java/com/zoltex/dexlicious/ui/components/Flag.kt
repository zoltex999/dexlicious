package com.zoltex.dexlicious.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp

private val UnionBlue = Color(0xFF012169)
private val UnionRed = Color(0xFFC8102E)

@Composable
fun Flag(language: String, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / 30f
        val circle = Path().apply { addOval(Rect(Offset.Zero, this@Canvas.size)) }
        clipPath(circle) {
            scale(unit, unit, pivot = Offset.Zero) {
                when (language) {
                    "en" -> unionJack()
                    "de" -> bands(horizontal = true, listOf(Color(0xFF000000), Color(0xFFDD0000), Color(0xFFFFCE00)))
                    else -> bands(horizontal = false, listOf(Color(0xFF0055A4), Color(0xFFFFFFFF), Color(0xFFEF4135)))
                }
            }
            drawCircle(
                Brush.radialGradient(
                    0f to Color.White.copy(alpha = 0.28f),
                    0.55f to Color.White.copy(alpha = 0f),
                    1f to Color.Black.copy(alpha = 0.22f),
                    center = Offset(this.size.width * 0.35f, this.size.height * 0.28f),
                    radius = this.size.minDimension * 0.75f,
                ),
            )
        }
        val ring = this.size.minDimension * 0.05f
        drawCircle(Color.White.copy(alpha = 0.16f), radius = this.size.minDimension / 2 - ring / 2, style = Stroke(ring))
    }
}

private fun DrawScope.bands(horizontal: Boolean, colors: List<Color>) {
    colors.forEachIndexed { i, color ->
        if (horizontal) {
            drawRect(color, Offset(0f, i * 10f), Size(30f, 10f))
        } else {
            drawRect(color, Offset(i * 10f, 0f), Size(10f, 30f))
        }
    }
}

private fun DrawScope.unionJack() {
    translate(left = -15f) {
        drawRect(UnionBlue, Offset.Zero, Size(60f, 30f))
        drawLine(Color.White, Offset(0f, 0f), Offset(60f, 30f), strokeWidth = 6f)
        drawLine(Color.White, Offset(60f, 0f), Offset(0f, 30f), strokeWidth = 6f)
        val counterchange = Path().apply {
            moveTo(30f, 15f)
            lineTo(60f, 15f)
            lineTo(60f, 30f)
            close()
            moveTo(30f, 15f)
            lineTo(30f, 30f)
            lineTo(0f, 30f)
            close()
            moveTo(30f, 15f)
            lineTo(0f, 15f)
            lineTo(0f, 0f)
            close()
            moveTo(30f, 15f)
            lineTo(30f, 0f)
            lineTo(60f, 0f)
            close()
        }
        clipPath(counterchange) {
            drawLine(UnionRed, Offset(0f, 0f), Offset(60f, 30f), strokeWidth = 4f)
            drawLine(UnionRed, Offset(60f, 0f), Offset(0f, 30f), strokeWidth = 4f)
        }
        drawLine(Color.White, Offset(30f, 0f), Offset(30f, 30f), strokeWidth = 10f)
        drawLine(Color.White, Offset(0f, 15f), Offset(60f, 15f), strokeWidth = 10f)
        drawLine(UnionRed, Offset(30f, 0f), Offset(30f, 30f), strokeWidth = 6f)
        drawLine(UnionRed, Offset(0f, 15f), Offset(60f, 15f), strokeWidth = 6f)
    }
}
