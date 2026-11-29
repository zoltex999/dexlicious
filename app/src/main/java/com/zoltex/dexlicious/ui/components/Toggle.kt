package com.zoltex.dexlicious.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

data class ToggleItem(val label: String, val selected: Boolean, val onClick: () -> Unit)

@Composable
private fun DexToggle(item: ToggleItem, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(Tokens.RadiusToggle)
    Box(
        modifier = modifier
            .heightIn(min = 44.dp)
            .background(if (item.selected) Tokens.Accent else Tokens.Surface1, shape)
            .border(1.dp, if (item.selected) Tokens.Accent else Tokens.Line, shape)
            .semantics { selected = item.selected }
            .pressable(role = Role.Tab, onClick = item.onClick)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            item.label,
            style = Type.Toggle.copy(
                color = if (item.selected) Tokens.AccentInk else Tokens.Ink,
                textAlign = TextAlign.Center,
            ),
        )
    }
}

@Composable
fun ToggleGrid(items: List<ToggleItem>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { DexToggle(it, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DexSwitch(checked: Boolean) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .size(width = 40.dp, height = 24.dp)
            .background(if (checked) Tokens.Accent else Tokens.Surface2, shape)
            .border(1.dp, if (checked) Tokens.Accent else Tokens.Line, shape),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = if (checked) 19.dp else 3.dp)
                .size(17.dp)
                .background(if (checked) Tokens.AccentInk else Tokens.Muted, CircleShape),
        )
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onToggle: () -> Unit, divider: Boolean) {
    val state = stringResource(if (checked) R.string.switch_on else R.string.switch_off)
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { stateDescription = state }
                .pressable(role = Role.Switch, onClick = onToggle),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicText(label, style = Type.Body, modifier = Modifier.weight(1f))
            DexSwitch(checked)
        }
        if (divider) Divider()
    }
}

@Composable
fun Divider() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Tokens.Line),
    )
}

@Composable
fun CheckRow(label: String, count: Int, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .semantics { selected = checked }
            .pressable(role = Role.Checkbox, onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val shape = RoundedCornerShape(6.dp)
        Box(
            Modifier
                .size(20.dp)
                .background(if (checked) Tokens.Accent else Color.Transparent, shape)
                .border(1.5.dp, if (checked) Tokens.Accent else Tokens.Line, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) DexIcon(DexIcons.Check, Tokens.AccentInk, size = 14.dp)
        }
        BasicText(label, style = Type.Body, modifier = Modifier.weight(1f), maxLines = 1)
        BasicText(count.toString(), style = Type.Body.copy(color = Tokens.Muted, fontFeatureSettings = "tnum"))
    }
}

@Composable
fun LabeledGroup(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicText(label, style = Type.Label)
        content()
    }
}
