package com.zoltex.dexlicious.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.zoltex.dexlicious.ui.theme.LocalReduceMotion
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

@Composable
fun <T : Any> DexSheet(
    state: T?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    heightFraction: Float? = null,
    scrim: Color = Tokens.Scrim,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    var last by remember { mutableStateOf(state) }
    if (state != null) last = state
    val visible = state != null
    val reduceMotion = LocalReduceMotion.current
    if (visible) BackHandler(onBack = onDismiss)
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = if (reduceMotion) EnterTransition.None else fadeIn(tween(180)),
            exit = if (reduceMotion) ExitTransition.None else fadeOut(tween(160)),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(scrim)
                    .pointerInput(Unit) { detectTapGestures { onDismiss() } },
            )
        }
        AnimatedVisibility(
            visible = visible,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = if (reduceMotion) EnterTransition.None else slideInVertically(tween(240)) { it },
            exit = if (reduceMotion) ExitTransition.None else slideOutVertically(tween(200)) { it },
        ) {
            val shape = RoundedCornerShape(topStart = Tokens.RadiusSheet, topEnd = Tokens.RadiusSheet)
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .let { if (heightFraction != null) it.fillMaxHeight(heightFraction) else it }
                    .background(Tokens.Surface1, shape)
                    .border(1.dp, Tokens.Line, shape)
                    .pointerInput(Unit) { detectTapGestures { } }
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(Tokens.Gap),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 38.dp, height = 4.dp)
                        .background(Tokens.Line, RoundedCornerShape(4.dp)),
                )
                last?.let { content(it) }
            }
        }
    }
}

@Composable
fun DexModal(visible: Boolean, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    if (!visible) return
    BackHandler(onBack = onDismiss)
    Box(
        Modifier
            .fillMaxSize()
            .background(Tokens.ModalScrim)
            .pointerInput(Unit) { detectTapGestures { onDismiss() } }
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        val shape = RoundedCornerShape(31.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Tokens.Surface1, shape)
                .border(1.dp, Tokens.Line, shape)
                .pointerInput(Unit) { detectTapGestures { } }
                .padding(start = 18.dp, end = 18.dp, top = 22.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Tokens.Gap),
            content = content,
        )
    }
}

data class MenuItem(val label: String, val danger: Boolean = false, val onClick: () -> Unit)

@Composable
fun DexMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    items: List<MenuItem>,
    alignment: Alignment = Alignment.TopEnd,
    offset: IntOffset = IntOffset(0, 0),
) {
    if (!expanded) return
    Popup(
        alignment = alignment,
        offset = offset,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        val shape = RoundedCornerShape(Tokens.RadiusField)
        Column(
            Modifier
                .width(230.dp)
                .background(Tokens.Surface2, shape)
                .border(1.dp, Tokens.Line, shape)
                .padding(vertical = 6.dp),
        ) {
            items.forEach { item ->
                BasicText(
                    item.label,
                    style = Type.Body.copy(
                        color = if (item.danger) Tokens.Danger else Tokens.Ink,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .pressable {
                            onDismiss()
                            item.onClick()
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
        }
    }
}
