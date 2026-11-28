package com.zoltex.dexlicious.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.zoltex.dexlicious.container
import com.zoltex.dexlicious.data.CardSize
import com.zoltex.dexlicious.data.Dex
import com.zoltex.dexlicious.data.Product
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type
import java.io.File

@Composable
fun ProductPhoto(path: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val version by context.container.photoStore.version.collectAsStateWithLifecycle()
    Box(modifier.background(Tokens.Surface2)) {
        if (path != null) {
            val request = remember(path, version) {
                val file = File(path)
                ImageRequest.Builder(context)
                    .data(file)
                    .memoryCacheKey(path + ":" + file.lastModified())
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductCard(product: Product, size: CardSize, onClick: () -> Unit, onLongClick: () -> Unit) {
    val small = size == CardSize.SMALL
    val large = size == CardSize.LARGE
    val shape = RoundedCornerShape(if (small) 20.dp else Tokens.RadiusCard)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Tokens.Card, shape)
            .border(1.dp, Tokens.Line, shape)
            .clip(shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(if (small) 6.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(if (small) 3.dp else 5.dp),
    ) {
        ProductPhoto(
            product.photoPath,
            Modifier
                .fillMaxWidth()
                .aspectRatio(if (large) 1.6f else 1f)
                .clip(RoundedCornerShape(if (small) 14.dp else Tokens.RadiusThumb)),
        )
        BasicText(
            Dex.format(product.dexNumber),
            style = Type.Dex.copy(fontSize = if (large) 13.sp else 11.sp),
            modifier = Modifier.padding(start = 2.dp, top = 2.dp),
        )
        BasicText(
            product.name,
            style = Type.CardName.copy(fontSize = if (small) 11.sp else if (large) 16.sp else 13.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 2.dp),
        )
        if (!small) {
            Stars(
                rating = product.rating,
                size = if (large) 14.dp else 11.dp,
                modifier = Modifier.padding(start = 2.dp, bottom = 2.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProductRow(product: Product, subtitle: String, onClick: () -> Unit, onLongClick: () -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            ProductPhoto(
                product.photoPath,
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(Tokens.RadiusToggle)),
            )
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    BasicText(Dex.format(product.dexNumber), style = Type.Dex.copy(fontSize = 13.sp))
                    BasicText(
                        product.name,
                        style = Type.CardName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicText(
                    subtitle,
                    style = Type.BodySmall.copy(color = Tokens.Muted, fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Stars(rating = product.rating, size = 11.dp)
        }
        Divider()
    }
}

fun Modifier.dashedBorder(color: Color, radius: Dp, width: Dp = 1.5.dp): Modifier = drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
    )
}
