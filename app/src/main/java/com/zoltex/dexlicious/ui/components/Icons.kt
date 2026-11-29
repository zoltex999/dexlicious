package com.zoltex.dexlicious.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object DexIcons {
    private fun circle(cx: Float, cy: Float, r: Float) =
        "M${cx - r},$cy a$r,$r 0 1,0 ${2 * r},0 a$r,$r 0 1,0 ${-2 * r},0"

    private fun rect(x: Float, y: Float, w: Float, h: Float, r: Float) =
        "M${x + r},$y h${w - 2 * r} a$r,$r 0 0 1 $r,$r v${h - 2 * r} a$r,$r 0 0 1 ${-r},$r " +
            "h${-(w - 2 * r)} a$r,$r 0 0 1 ${-r},${-r} v${-(h - 2 * r)} a$r,$r 0 0 1 $r,${-r} z"

    private fun icon(name: String, strokeWidth: Float = 2f, fills: List<String> = emptyList(), paths: Array<String> = emptyArray()): ImageVector {
        val builder = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        paths.forEach { data ->
            builder.addPath(
                pathData = addPathNodes(data),
                stroke = SolidColor(Color.White),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        fills.forEach { data -> builder.addPath(pathData = addPathNodes(data), fill = SolidColor(Color.White)) }
        return builder.build()
    }

    val Search = icon("search", paths = arrayOf(circle(11f, 11f, 7f), "M20 20l-4-4"))
    val Filter = icon(
        "filter",
        paths = arrayOf("M4 7h10M18 7h2M4 17h4M12 17h8", circle(16f, 7f, 2f), circle(10f, 17f, 2f)),
    )
    val Grid = icon(
        "grid",
        paths = arrayOf(
            rect(4f, 4f, 7f, 7f, 2f),
            rect(13f, 4f, 7f, 7f, 2f),
            rect(4f, 13f, 7f, 7f, 2f),
            rect(13f, 13f, 7f, 7f, 2f),
        ),
    )
    val Rows = icon(
        "list",
        paths = arrayOf(rect(4f, 5f, 5f, 5f, 1.5f), rect(4f, 14f, 5f, 5f, 1.5f), "M12 7.5h8M12 16.5h8"),
    )
    val Back = icon("back", paths = arrayOf("M15 5l-7 7 7 7"))
    val More = icon(
        "more",
        fills = listOf(circle(12f, 5f, 1.6f), circle(12f, 12f, 1.6f), circle(12f, 19f, 1.6f)),
    )
    val Flash = icon("flash", paths = arrayOf("M13 3L5 14h6l-1 7 8-11h-6z"))
    val Keyboard = icon(
        "keyboard",
        paths = arrayOf(rect(3f, 6f, 18f, 12f, 2.5f), "M7 10h.01M11 10h.01M15 10h.01M8 14h8"),
    )
    val Camera = icon("camera", paths = arrayOf("M4 8h3l2-3h6l2 3h3v11H4z", circle(12f, 13f, 3.5f)))
    val Up = icon("up", paths = arrayOf("M6 15l6-6 6 6"))
    val Scan = icon("scan", paths = arrayOf("M4 8V5h3M17 5h3v3M20 16v3h-3M7 19H4v-3M8 9v6M11 9v6M14 9v6M17 9v6"))
    private fun gearOutline(): String {
        val teeth = 8
        val outer = 9.6f
        val inner = 7.3f
        val step = 2 * PI / teeth
        fun point(radius: Float, angle: Double) =
            "${"%.2f".format(Locale.ROOT, 12 + radius * cos(angle))} ${"%.2f".format(Locale.ROOT, 12 + radius * sin(angle))}"
        return buildString {
            repeat(teeth) { i ->
                val angle = i * step
                append(if (i == 0) "M" else "L").append(point(inner, angle - 0.33))
                append("L").append(point(outer, angle - 0.2))
                append("L").append(point(outer, angle + 0.2))
                append("L").append(point(inner, angle + 0.33))
                append("A$inner $inner 0 0 1 ").append(point(inner, angle + step - 0.33))
            }
            append("Z")
        }
    }

    val Gear = icon("gear", strokeWidth = 1.9f, paths = arrayOf(gearOutline(), circle(12f, 12f, 3.1f)))
    val Moon = icon("moon", fills = listOf("M20.5 14.2A8.5 8.5 0 0 1 9.8 3.5a8.5 8.5 0 1 0 10.7 10.7z"))
    val Sun = icon(
        "sun",
        strokeWidth = 2.2f,
        fills = listOf(circle(12f, 12f, 4.3f)),
        paths = arrayOf("M12 2.5v2.2M12 19.3v2.2M2.5 12h2.2M19.3 12h2.2M5.3 5.3l1.6 1.6M17.1 17.1l1.6 1.6M5.3 18.7l1.6-1.6M17.1 6.9l1.6-1.6"),
    )
    val Auto = icon("auto", strokeWidth = 2.2f, fills = listOf("M12 3.7a8.3 8.3 0 0 0 0 16.6z"), paths = arrayOf(circle(12f, 12f, 8.3f)))
    val CardsSmall = icon(
        "cards_small",
        fills = listOf(3f, 9.5f, 16f).flatMap { y -> listOf(3f, 9.5f, 16f).map { x -> rect(x, y, 5f, 5f, 1.4f) } },
    )
    val CardsMedium = icon(
        "cards_medium",
        fills = listOf(3f, 13f).flatMap { y -> listOf(3f, 13f).map { x -> rect(x, y, 8f, 8f, 2f) } },
    )
    val CardsLarge = icon("cards_large", fills = listOf(rect(3f, 3f, 18f, 18f, 4f)))
    val Check = icon("check", paths = arrayOf("M5 12.5l4.5 4.5L19 7.5"))
    val Pen = icon("pen", paths = arrayOf("M4 20h4L19 9l-4-4L4 16z"))
    val WifiOff = icon(
        "wifi_off",
        fills = listOf(circle(12f, 19.3f, 1.2f)),
        paths = arrayOf(
            "M2.5 8.8a14 14 0 0 1 19 0M5.5 12.3a9.5 9.5 0 0 1 13 0M8.7 15.7a4.8 4.8 0 0 1 6.6 0",
            "M4 3.5l16 17",
        ),
    )
    val Undo = icon("undo", paths = arrayOf("M9 14L4 9l5-5", "M4 9h10a6 6 0 0 1 0 12h-3"))

    private const val STAR = "M12 2.6l2.9 6 6.5.8-4.8 4.5 1.2 6.5L12 17.3l-5.8 3.1 1.2-6.5L2.6 9.4l6.5-.8z"
    val StarFilled = ImageVector.Builder("star_filled", 24.dp, 24.dp, 24f, 24f)
        .addPath(
            pathData = addPathNodes(STAR),
            fill = SolidColor(Color.White),
            stroke = SolidColor(Color.White),
            strokeLineWidth = 1.6f,
            strokeLineJoin = StrokeJoin.Round,
        )
        .build()
    val StarEmpty = icon("star_empty", strokeWidth = 1.6f, paths = arrayOf(STAR))
}

@Composable
fun DexIcon(icon: ImageVector, tint: Color, modifier: Modifier = Modifier, size: Dp = 18.dp, contentDescription: String? = null) {
    Image(
        imageVector = icon,
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.size(size),
    )
}
