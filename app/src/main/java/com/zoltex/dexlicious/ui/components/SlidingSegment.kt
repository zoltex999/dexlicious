package com.zoltex.dexlicious.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zoltex.dexlicious.ui.theme.LocalReduceMotion
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

class SegmentOption(
    val label: String,
    val icon: ImageVector? = null,
    val flag: String? = null,
)

private val SegmentHeight = 52.dp
private val SegmentInset = 4.dp

@Composable
fun SlidingSegment(options: List<SegmentOption>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val reduceMotion = LocalReduceMotion.current
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .height(SegmentHeight)
                .background(Tokens.Surface1, CircleShape)
                .border(1.dp, Tokens.Line, CircleShape)
                .padding(SegmentInset),
        ) {
            val slot = maxWidth / options.size
            val offset by animateDpAsState(
                targetValue = slot * selected,
                animationSpec = if (reduceMotion) snap() else spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
                label = "segment",
            )
            Box(
                Modifier
                    .offset { IntOffset(offset.roundToPx(), 0) }
                    .width(slot)
                    .fillMaxHeight()
                    .background(Tokens.Accent, CircleShape),
            )
            Row(Modifier.fillMaxSize()) {
                options.forEachIndexed { index, option ->
                    SegmentSlot(option, index == selected, slot, reduceMotion) { onSelect(index) }
                }
            }
        }
        BasicText(
            options[selected].label,
            style = Type.Label.copy(textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SegmentSlot(option: SegmentOption, selected: Boolean, width: Dp, reduceMotion: Boolean, onClick: () -> Unit) {
    val tint by animateColorAsState(
        targetValue = if (selected) Tokens.AccentInk else Tokens.Muted,
        animationSpec = if (reduceMotion) snap() else tween(220),
        label = "segmentTint",
    )
    Box(
        Modifier
            .width(width)
            .fillMaxHeight()
            .semantics { this.selected = selected }
            .pressable(role = Role.RadioButton, label = option.label, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (option.flag != null) {
            Flag(option.flag, 28.dp)
        } else if (option.icon != null) {
            DexIcon(option.icon, tint, size = 22.dp)
        }
    }
}
