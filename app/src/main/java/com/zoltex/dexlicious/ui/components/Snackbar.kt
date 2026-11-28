package com.zoltex.dexlicious.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.data.Dex
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

private val BannerShape = RoundedCornerShape(21.dp)

@Composable
fun AddedBanner(dexNumber: Int, rating: Int, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, BannerShape)
            .background(Tokens.Ink, BannerShape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        BasicText(Dex.format(dexNumber), style = Type.Dex.copy(color = Tokens.Bg, fontSize = 15.sp))
        Stars(rating = rating, size = 16.dp, color = Tokens.BannerStar, modifier = Modifier.weight(1f))
        Box(
            Modifier
                .size(48.dp)
                .pressable(label = stringResource(R.string.cancel), onClick = onUndo),
            contentAlignment = Alignment.Center,
        ) {
            DexIcon(DexIcons.Undo, Tokens.Bg, contentDescription = stringResource(R.string.cancel))
        }
    }
}

@Composable
fun DeletedBanner(dexNumber: Int, onUndo: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, BannerShape)
            .background(Tokens.Ink, BannerShape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(
            Dex.format(dexNumber),
            style = Type.Dex.copy(color = Tokens.Bg, fontSize = 15.sp),
            modifier = Modifier.weight(1f),
        )
        BasicText(
            stringResource(R.string.cancel),
            style = Type.Button.copy(color = Tokens.BannerStar),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .pressable(onClick = onUndo)
                .padding(horizontal = 14.dp, vertical = 15.dp),
        )
    }
}

@Composable
fun Toast(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(16.dp, BannerShape)
            .background(Tokens.Ink, BannerShape)
            .semantics { liveRegion = LiveRegionMode.Polite }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        DexIcon(DexIcons.Check, Tokens.Bg)
        BasicText(text, style = Type.BodySmall.copy(color = Tokens.Bg, fontWeight = FontWeight.Bold))
    }
}
