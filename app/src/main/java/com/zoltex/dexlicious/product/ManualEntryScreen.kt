package com.zoltex.dexlicious.product

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.data.ProductType
import com.zoltex.dexlicious.data.Taste
import com.zoltex.dexlicious.scan.ScanViewModel
import com.zoltex.dexlicious.ui.components.DexField
import com.zoltex.dexlicious.ui.components.DexIcon
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.IconSquare
import com.zoltex.dexlicious.ui.components.ProductPhoto
import com.zoltex.dexlicious.ui.components.RatingInput
import com.zoltex.dexlicious.ui.components.ToggleGrid
import com.zoltex.dexlicious.ui.components.ToggleItem
import com.zoltex.dexlicious.ui.components.dashedBorder
import com.zoltex.dexlicious.ui.components.pressable
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

@Composable
fun ManualEntryScreen(viewModel: ScanViewModel, onBack: () -> Unit, onCapturePhoto: () -> Unit) {
    val draft by viewModel.manual.collectAsStateWithLifecycle()
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .background(Tokens.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = Tokens.ScreenPadding),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconSquare(DexIcons.Back, stringResource(R.string.cd_back), onBack)
            BasicText(stringResource(R.string.new_product), style = Type.Header)
        }
        val current = draft ?: return@Column
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Tokens.Gap),
        ) {
            val shape = RoundedCornerShape(Tokens.RadiusCard)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(if (current.photo != null) 200.dp else 120.dp)
                    .clip(shape)
                    .background(Tokens.Surface1, shape)
                    .dashedBorder(Tokens.Line, Tokens.RadiusCard)
                    .pressable(onClick = onCapturePhoto),
                contentAlignment = Alignment.Center,
            ) {
                val photo = current.photo
                if (photo != null) {
                    ProductPhoto(photo.absolutePath, Modifier.matchParentSize())
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DexIcon(DexIcons.Camera, Tokens.Accent, size = 26.dp)
                        BasicText(stringResource(R.string.take_photo), style = Type.BodySmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
            DexField(
                value = current.name,
                onValueChange = { value -> viewModel.updateManual { it.copy(name = value) } },
                placeholder = stringResource(R.string.hint_name),
            )
            DexField(
                value = current.brand,
                onValueChange = { value -> viewModel.updateManual { it.copy(brand = value) } },
                placeholder = stringResource(R.string.hint_brand),
            )
            CategoryToggles(
                type = current.type,
                taste = current.taste,
                onChange = { type, taste -> viewModel.updateManual { it.copy(type = type, taste = taste) } },
            )
            RatingInput(
                rating = 0,
                size = 34.dp,
                enabled = current.name.isNotBlank(),
                onRate = viewModel::saveManual,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp),
            )
        }
    }
}

@Composable
fun CategoryToggles(type: ProductType, taste: Taste, onChange: (ProductType, Taste) -> Unit) {
    ToggleGrid(
        listOf(
            ToggleItem(stringResource(R.string.type_drink), type == ProductType.BOISSON) { onChange(ProductType.BOISSON, taste) },
            ToggleItem(stringResource(R.string.type_snack), type == ProductType.SNACK) { onChange(ProductType.SNACK, taste) },
        ),
    )
    ToggleGrid(
        listOf(
            ToggleItem(stringResource(R.string.taste_sweet), taste == Taste.SUCRE) { onChange(type, Taste.SUCRE) },
            ToggleItem(stringResource(R.string.taste_salty), taste == Taste.SALE) { onChange(type, Taste.SALE) },
            ToggleItem(stringResource(R.string.taste_none), taste == Taste.AUCUN) { onChange(type, Taste.AUCUN) },
        ),
    )
}
