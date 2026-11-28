package com.zoltex.dexlicious.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.data.CardSize
import com.zoltex.dexlicious.data.Dex
import com.zoltex.dexlicious.data.Layout
import com.zoltex.dexlicious.data.Product
import com.zoltex.dexlicious.ui.components.DexButton
import com.zoltex.dexlicious.ui.components.DexField
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.DexMenu
import com.zoltex.dexlicious.ui.components.DexSheet
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.IconSquare
import com.zoltex.dexlicious.ui.components.MenuItem
import com.zoltex.dexlicious.ui.components.ProductCard
import com.zoltex.dexlicious.ui.components.ProductRow
import com.zoltex.dexlicious.ui.components.dashedBorder
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun CollectionScreen(
    viewModel: CollectionViewModel,
    onScan: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenProduct: (Long, Boolean) -> Unit,
    onChangePhoto: (Long) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    var showFilters by rememberSaveable { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Tokens.Bg),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = Tokens.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(Tokens.Gap),
        ) {
            Header(total = state.total, onOpenSettings = onOpenSettings)
            if (!state.loaded) return@Column
            if (state.total == 0) {
                EmptyDex(onScan)
                return@Column
            }
            val filtering = state.filters.active || state.query.isNotBlank()
            if (!filtering) Progress(state.total)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                DexField(
                    value = state.query,
                    onValueChange = viewModel::setQuery,
                    placeholder = stringResource(R.string.search_hint),
                    leadingIcon = DexIcons.Search,
                    modifier = Modifier.weight(1f),
                )
                IconSquare(
                    icon = DexIcons.Filter,
                    contentDescription = stringResource(R.string.cd_filters),
                    onClick = { showFilters = true },
                    size = 46.dp,
                    border = if (state.filters.active) Tokens.Accent else Tokens.Line,
                    tint = if (state.filters.active) Tokens.Accent else Tokens.Ink,
                )
                val grid = state.settings.layout == Layout.GRID
                IconSquare(
                    icon = if (grid) DexIcons.Rows else DexIcons.Grid,
                    contentDescription = stringResource(if (grid) R.string.cd_list else R.string.cd_grid),
                    onClick = viewModel::toggleLayout,
                    size = 46.dp,
                )
            }
            if (filtering) {
                val count = state.visible.size
                BasicText(
                    stringResource(if (count <= 1) R.string.products_one else R.string.products_many, count),
                    style = Type.Label.copy(fontWeight = Type.BodySmall.fontWeight),
                )
            }
            ProductCollection(
                products = state.visible,
                layout = state.settings.layout,
                cardSize = state.settings.cardSize,
                onOpen = { onOpenProduct(it, false) },
                onEdit = { onOpenProduct(it, true) },
                onChangePhoto = onChangePhoto,
                onDelete = viewModel::delete,
            )
        }

        if (state.total > 0) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Brush.verticalGradient(0f to Color.Transparent, 0.7f to Tokens.Bg)),
            )
            if (deleted == null) {
                DexButton(
                    text = stringResource(R.string.scan),
                    onClick = onScan,
                    icon = DexIcons.Scan,
                    shape = RoundedCornerShape(29.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 22.dp),
                )
            }
        }

        DexSheet(state = if (showFilters) state else null, onDismiss = { showFilters = false }) { current ->
            FilterSheetContent(
                state = current,
                onUpdate = viewModel::updateFilters,
                onReset = viewModel::resetFilters,
                onClose = { showFilters = false },
            )
        }
    }
}

@Composable
private fun Header(total: Int, onOpenSettings: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val word = stringResource(if (total <= 1) R.string.discovered_one else R.string.discovered_many)
        BasicText(
            buildAnnotatedString {
                withStyle(SpanStyle(color = Tokens.Accent, fontFeatureSettings = "tnum")) { append(total.toString()) }
                append(" ")
                append(word)
            },
            style = Type.ScreenTitle,
            modifier = Modifier.weight(1f),
        )
        IconSquare(DexIcons.Gear, stringResource(R.string.cd_settings), onOpenSettings)
    }
}

@Composable
private fun Progress(total: Int) {
    val next = Dex.nextMilestone(total)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val shape = RoundedCornerShape(8.dp)
        Box(
            Modifier
                .weight(1f)
                .height(8.dp)
                .clip(shape)
                .background(Tokens.Surface2),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(total.toFloat() / next)
                    .height(8.dp)
                    .background(Tokens.Accent, shape),
            )
        }
        BasicText(
            stringResource(R.string.progress_format, total, next),
            style = Type.Label.copy(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun EmptyDex(onScan: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Tokens.Gap, Alignment.CenterVertically),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 6.dp)) {
            (0 until 2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..3).forEach { col ->
                        DashedSlot(Dex.format(row * 3 + col))
                    }
                }
            }
        }
        BasicText(stringResource(R.string.empty_dex), style = Type.Heading)
        FullButton(stringResource(R.string.scan), onScan)
    }
}

@Composable
private fun DashedSlot(label: String) {
    Box(
        Modifier
            .size(54.dp)
            .dashedBorder(Tokens.Line, 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(label, style = Type.Dex.copy(color = Tokens.Muted, fontSize = 11.sp))
    }
}

@Composable
private fun ProductCollection(
    products: List<Product>,
    layout: Layout,
    cardSize: CardSize,
    onOpen: (Long) -> Unit,
    onEdit: (Long) -> Unit,
    onChangePhoto: (Long) -> Unit,
    onDelete: (Product) -> Unit,
) {
    val padding = PaddingValues(bottom = 120.dp)
    var menuFor by remember { mutableStateOf<Long?>(null) }
    val menu: @Composable (Product) -> Unit = { product ->
        DexMenu(
            expanded = menuFor == product.id,
            onDismiss = { menuFor = null },
            alignment = Alignment.Center,
            offset = IntOffset(0, 0),
            items = listOf(
                MenuItem(stringResource(R.string.menu_edit)) { onEdit(product.id) },
                MenuItem(stringResource(R.string.menu_change_photo)) { onChangePhoto(product.id) },
                MenuItem(stringResource(R.string.menu_delete), danger = true) { onDelete(product) },
            ),
        )
    }
    if (layout == Layout.LIST) {
        val locale = LocalConfiguration.current.locales[0]
        val formatter = remember(locale) { SimpleDateFormat("d MMM", locale) }
        LazyColumn(contentPadding = padding, modifier = Modifier.fillMaxSize()) {
            items(products, key = { it.id }, contentType = { "row" }) { product ->
                Box {
                    val date = formatter.format(Date(product.addedAt))
                    val subtitle = if (product.brand.isBlank()) {
                        date
                    } else {
                        stringResource(R.string.brand_date, product.brand, date)
                    }
                    ProductRow(product, subtitle, onClick = { onOpen(product.id) }, onLongClick = { menuFor = product.id })
                    menu(product)
                }
            }
        }
    } else {
        val columns = when (cardSize) {
            CardSize.SMALL -> 3
            CardSize.MEDIUM -> 2
            CardSize.LARGE -> 1
        }
        val gap = if (cardSize == CardSize.SMALL) 7.dp else 10.dp
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = padding,
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(products, key = { it.id }, contentType = { "card" }) { product ->
                Box {
                    ProductCard(product, cardSize, onClick = { onOpen(product.id) }, onLongClick = { menuFor = product.id })
                    menu(product)
                }
            }
        }
    }
}
