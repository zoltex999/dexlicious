package com.zoltex.dexlicious.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

@OptIn(ExperimentalFoundationApi::class)
fun Modifier.pressable(
    enabled: Boolean = true,
    role: Role = Role.Button,
    label: String? = null,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    this
        .alpha(if (pressed) 0.72f else 1f)
        .combinedClickable(
            interactionSource = source,
            indication = null,
            enabled = enabled,
            role = role,
            onClickLabel = label,
            onLongClick = onLongClick,
            onClick = onClick,
        )
}

enum class ButtonStyle { Primary, Ghost, Danger }

@Composable
fun DexButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: ButtonStyle = ButtonStyle.Primary,
    icon: ImageVector? = null,
    shape: Shape = RoundedCornerShape(Tokens.RadiusButton),
) {
    val (background, content, border) = when (style) {
        ButtonStyle.Primary -> Triple(Tokens.Accent, Tokens.AccentInk, Tokens.Accent)
        ButtonStyle.Ghost -> Triple(Tokens.Surface1, Tokens.Ink, Tokens.Line)
        ButtonStyle.Danger -> Triple(Color.Transparent, Tokens.Danger, Tokens.DangerLine)
    }
    Row(
        modifier = modifier
            .heightIn(min = 50.dp)
            .background(background, shape)
            .border(1.dp, border, shape)
            .pressable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) DexIcon(icon, content)
        BasicText(text, style = Type.Button.copy(color = content, textAlign = TextAlign.Center))
    }
}

@Composable
fun FullButton(text: String, onClick: () -> Unit, style: ButtonStyle = ButtonStyle.Primary) {
    DexButton(text = text, onClick = onClick, style = style, modifier = Modifier.fillMaxWidth())
}

@Composable
fun IconSquare(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    background: Color = Tokens.Surface1,
    border: Color = Tokens.Line,
    tint: Color = Tokens.Ink,
    shape: Shape = RoundedCornerShape(Tokens.RadiusIconButton),
    iconSize: Dp = 18.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(background, shape)
            .border(1.dp, border, shape)
            .pressable(label = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        DexIcon(icon, tint, size = iconSize, contentDescription = contentDescription)
    }
}

@Composable
fun OverlayIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    highlighted: Boolean = false,
    round: Boolean = false,
) {
    IconSquare(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        size = size,
        background = if (highlighted) Tokens.Accent else Tokens.OverlayButton,
        border = if (highlighted) Tokens.Accent else Tokens.OverlayBorder,
        tint = if (highlighted) Tokens.AccentInk else Color.White,
        shape = if (round) CircleShape else RoundedCornerShape(Tokens.RadiusIconButton),
        iconSize = if (size > 48.dp) 22.dp else 18.dp,
    )
}
