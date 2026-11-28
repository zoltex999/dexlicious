package com.zoltex.dexlicious.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.ui.theme.LocalReduceMotion
import com.zoltex.dexlicious.ui.theme.Tokens
import kotlinx.coroutines.launch

@Composable
fun Stars(rating: Int, size: Dp, modifier: Modifier = Modifier, color: Color = Tokens.Accent, gap: Dp = 2.dp) {
    val description = stringResource(R.string.cd_stars, rating)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        repeat(5) { index -> StarGlyph(filled = index < rating, size = size, color = color) }
    }
}

@Composable
private fun StarGlyph(filled: Boolean, size: Dp, color: Color, modifier: Modifier = Modifier) {
    if (filled) {
        DexIcon(DexIcons.StarFilled, color, modifier, size)
    } else {
        DexIcon(DexIcons.StarEmpty, color, modifier.alpha(Tokens.EMPTY_STAR_ALPHA), size)
    }
}

@Composable
fun RatingInput(
    rating: Int,
    size: Dp,
    onRate: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    gap: Dp = 6.dp,
) {
    val reduceMotion = LocalReduceMotion.current
    val scope = rememberCoroutineScope()
    val scales = remember { List(5) { Animatable(1f) } }
    Row(
        modifier = modifier.alpha(if (enabled) 1f else 0.4f),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(5) { index ->
            val value = index + 1
            Box(
                modifier = Modifier
                    .size(size + 8.dp)
                    .graphicsLayer {
                        scaleX = scales[index].value
                        scaleY = scales[index].value
                    }
                    .pressable(enabled = enabled, label = stringResource(R.string.cd_stars, value)) {
                        if (!reduceMotion) {
                            scope.launch {
                                scales[index].animateTo(1.25f, tween(90))
                                scales[index].animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                            }
                        }
                        onRate(value)
                    },
                contentAlignment = Alignment.Center,
            ) {
                StarGlyph(filled = index < rating, size = size, color = Tokens.Accent)
            }
        }
    }
}
