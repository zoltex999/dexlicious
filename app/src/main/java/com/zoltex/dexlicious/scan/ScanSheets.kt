package com.zoltex.dexlicious.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.data.Dex
import com.zoltex.dexlicious.ui.components.ButtonStyle
import com.zoltex.dexlicious.ui.components.DexIcon
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.IconSquare
import com.zoltex.dexlicious.ui.components.ProductPhoto
import com.zoltex.dexlicious.ui.components.RatingInput
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type
import java.io.File

val DexOnPhoto = Type.Dex.copy(
    fontSize = 15.sp,
    shadow = Shadow(color = Color.Black.copy(alpha = 0.55f), blurRadius = 10f),
)

@Composable
fun HeroPhoto(
    photoPath: String?,
    dexNumber: Int,
    height: Dp,
    modifier: Modifier = Modifier,
    onChangePhoto: (() -> Unit)? = null,
    highlightCamera: Boolean = false,
) {
    val shape = RoundedCornerShape(Tokens.RadiusCard)
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(Tokens.Surface2, shape),
    ) {
        ProductPhoto(photoPath, Modifier.matchParentSize())
        BasicText(
            Dex.format(dexNumber),
            style = DexOnPhoto,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 12.dp),
        )
        if (onChangePhoto != null) {
            IconSquare(
                icon = DexIcons.Camera,
                contentDescription = stringResource(R.string.menu_change_photo),
                onClick = onChangePhoto,
                size = if (highlightCamera) 48.dp else 40.dp,
                background = if (highlightCamera) Tokens.Accent else Tokens.Bg,
                border = if (highlightCamera) Tokens.Accent else Tokens.Line,
                tint = if (highlightCamera) Tokens.AccentInk else Tokens.Ink,
                shape = RoundedCornerShape(12.dp),
                iconSize = if (highlightCamera) 22.dp else 18.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
            )
        }
    }
}

@Composable
fun ColumnScope.FoundSheetContent(draft: FoundDraft, onRate: (Int) -> Unit, onChangePhoto: () -> Unit) {
    HeroPhoto(
        photoPath = draft.photo?.let(File::getAbsolutePath),
        dexNumber = draft.dexNumber,
        height = 220.dp,
        onChangePhoto = onChangePhoto,
        highlightCamera = draft.photo == null && !draft.photoLoading,
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        BasicText(
            draft.name,
            style = Type.ProductName.copy(textAlign = TextAlign.Center),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (draft.brand.isNotBlank()) {
            BasicText(draft.brand, style = Type.Body.copy(color = Tokens.Muted, textAlign = TextAlign.Center))
        }
    }
    RatingInput(
        rating = 0,
        size = 44.dp,
        onRate = onRate,
        modifier = Modifier.align(Alignment.CenterHorizontally),
    )
}

@Composable
fun ColumnScope.MessageSheetContent(
    icon: ImageVector,
    title: String,
    primary: String,
    onPrimary: () -> Unit,
    secondary: String,
    onSecondary: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(64.dp)
                .background(Tokens.Surface1, CircleShape)
                .border(1.dp, Tokens.Line, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            DexIcon(icon, Tokens.Accent, size = 28.dp)
        }
        BasicText(title, style = Type.Heading)
    }
    FullButton(primary, onPrimary)
    FullButton(secondary, onSecondary, ButtonStyle.Ghost)
}
