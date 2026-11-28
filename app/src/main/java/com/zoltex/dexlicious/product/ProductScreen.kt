package com.zoltex.dexlicious.product

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.collection.CollectionViewModel
import com.zoltex.dexlicious.data.Product
import com.zoltex.dexlicious.data.ProductType
import com.zoltex.dexlicious.data.Taste
import com.zoltex.dexlicious.scan.HeroPhoto
import com.zoltex.dexlicious.ui.components.DexField
import com.zoltex.dexlicious.ui.components.DexIcon
import com.zoltex.dexlicious.ui.components.DexIcons
import com.zoltex.dexlicious.ui.components.DexMenu
import com.zoltex.dexlicious.ui.components.DexSheet
import com.zoltex.dexlicious.ui.components.IconSquare
import com.zoltex.dexlicious.ui.components.MenuItem
import com.zoltex.dexlicious.ui.components.RatingInput
import com.zoltex.dexlicious.ui.components.Toast
import com.zoltex.dexlicious.ui.components.pressable
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun ProductScreen(
    viewModel: CollectionViewModel,
    id: Long,
    startEditing: Boolean,
    duplicate: Boolean,
    onBack: () -> Unit,
    onChangePhoto: () -> Unit,
) {
    val flow = remember(id) { viewModel.product(id) }
    val product by flow.collectAsStateWithLifecycle(initialValue = null)
    var seen by remember { mutableStateOf(false) }
    var showToast by rememberSaveable { mutableStateOf(duplicate) }

    LaunchedEffect(product) {
        if (product != null) seen = true else if (seen) onBack()
    }
    LaunchedEffect(showToast) {
        if (showToast) {
            delay(2_000)
            showToast = false
        }
    }
    BackHandler(onBack = onBack)

    Box(
        Modifier
            .fillMaxSize()
            .background(Tokens.Bg),
    ) {
        val current = product
        if (current != null) {
            ProductContent(
                product = current,
                viewModel = viewModel,
                startEditing = startEditing,
                onBack = onBack,
                onChangePhoto = onChangePhoto,
            )
        }
        if (showToast) {
            Toast(
                stringResource(R.string.duplicate),
                Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun ProductContent(
    product: Product,
    viewModel: CollectionViewModel,
    startEditing: Boolean,
    onBack: () -> Unit,
    onChangePhoto: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var menuOpen by remember { mutableStateOf(false) }
    var categoryOpen by rememberSaveable { mutableStateOf(false) }
    var editingName by rememberSaveable { mutableStateOf(startEditing) }
    var editingComment by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable(product.id) { mutableStateOf(product.name) }
    var brand by rememberSaveable(product.id) { mutableStateOf(product.brand) }
    var comment by rememberSaveable(product.id) { mutableStateOf(product.comment) }
    var nameFocused by remember { mutableStateOf(false) }
    var brandFocused by remember { mutableStateOf(false) }
    var editTouched by remember { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }
    val commentFocus = remember { FocusRequester() }
    val locale = LocalConfiguration.current.locales[0]
    val dateFormat = remember(locale) { SimpleDateFormat("d MMM yyyy", locale) }

    BackHandler(enabled = editingName || editingComment) { focusManager.clearFocus() }

    LaunchedEffect(editingName) {
        if (editingName) {
            name = product.name
            brand = product.brand
            nameFocus.requestFocus()
        }
    }
    LaunchedEffect(editingComment) {
        if (editingComment) commentFocus.requestFocus()
    }
    LaunchedEffect(nameFocused, brandFocused) {
        if (nameFocused || brandFocused) {
            editTouched = true
            return@LaunchedEffect
        }
        if (!editingName || !editTouched) return@LaunchedEffect
        delay(120)
        viewModel.setNameBrand(product, name, brand)
        editingName = false
        editTouched = false
    }

    Column(
        Modifier
            .fillMaxSize()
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
        ) {
            IconSquare(DexIcons.Back, stringResource(R.string.cd_back), onBack)
            Box(Modifier.weight(1f))
            Box {
                IconSquare(DexIcons.More, stringResource(R.string.cd_more), { menuOpen = true })
                DexMenu(
                    expanded = menuOpen,
                    onDismiss = { menuOpen = false },
                    offset = IntOffset(0, with(LocalDensity.current) { 52.dp.roundToPx() }),
                    items = listOf(
                        MenuItem(stringResource(R.string.menu_change_photo), onClick = onChangePhoto),
                        MenuItem(stringResource(R.string.menu_edit_name)) { editingName = true },
                        MenuItem(stringResource(R.string.menu_delete), danger = true) {
                            viewModel.delete(product)
                            onBack()
                        },
                    ),
                )
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(Tokens.Gap),
        ) {
            HeroPhoto(product.photoPath, product.dexNumber, 210.dp)
            if (editingName) {
                DexField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = stringResource(R.string.hint_name),
                    focusRequester = nameFocus,
                    modifier = Modifier.onFocusChanged { nameFocused = it.isFocused },
                )
                DexField(
                    value = brand,
                    onValueChange = { brand = it },
                    placeholder = stringResource(R.string.hint_brand),
                    modifier = Modifier.onFocusChanged { brandFocused = it.isFocused },
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText(product.name, style = Type.ProductName)
                    if (product.brand.isNotBlank()) BasicText(product.brand, style = Type.Body.copy(color = Tokens.Muted))
                }
            }
            RatingInput(
                rating = product.rating,
                size = 30.dp,
                gap = 2.dp,
                onRate = { viewModel.setRating(product, it) },
            )
            CommentBlock(
                editing = editingComment,
                value = comment,
                onValueChange = { comment = it },
                focusRequester = commentFocus,
                onStartEditing = {
                    comment = product.comment
                    editingComment = true
                },
                onDone = {
                    viewModel.setComment(product, comment)
                    editingComment = false
                },
            )
            MetaRow(stringResource(R.string.added_on), dateFormat.format(Date(product.addedAt)))
            MetaRow(
                stringResource(R.string.category),
                categoryLabel(product.type, product.taste),
                accent = true,
                onClick = { categoryOpen = true },
            )
        }
    }

    DexSheet(state = if (categoryOpen) product else null, onDismiss = { categoryOpen = false }) { current ->
        CategoryToggles(
            type = current.type,
            taste = current.taste,
            onChange = { type, taste -> viewModel.setCategory(current, type, taste) },
        )
    }
}

@Composable
private fun CommentBlock(
    editing: Boolean,
    value: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester,
    onStartEditing: () -> Unit,
    onDone: () -> Unit,
) {
    if (editing) {
        DexField(
            value = value,
            onValueChange = onValueChange,
            placeholder = "",
            singleLine = false,
            minHeight = 62.dp,
            focusRequester = focusRequester,
            onFocusLost = onDone,
        )
        return
    }
    val shape = RoundedCornerShape(21.dp)
    val label = stringResource(R.string.cd_comment)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .background(Tokens.Surface1, shape)
            .border(1.dp, Tokens.Line, shape)
            .pressable(label = label, onClick = onStartEditing)
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BasicText(value, style = Type.BodySmall, modifier = Modifier.weight(1f))
        DexIcon(DexIcons.Pen, Tokens.Muted, size = 15.dp, contentDescription = label)
    }
}

@Composable
private fun MetaRow(label: String, value: String, accent: Boolean = false, onClick: (() -> Unit)? = null) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 32.dp)
            .let { if (onClick != null) it.pressable(onClick = onClick) else it },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicText(label, style = Type.BodySmall.copy(color = Tokens.Muted), modifier = Modifier.weight(1f))
        BasicText(
            value,
            style = Type.BodySmall.copy(
                color = if (accent) Tokens.Accent else Tokens.Ink,
                fontWeight = if (accent) FontWeight.ExtraBold else FontWeight.Medium,
                textAlign = TextAlign.End,
            ),
        )
    }
}

@Composable
fun categoryLabel(type: ProductType, taste: Taste): String {
    val typeLabel = stringResource(if (type == ProductType.BOISSON) R.string.type_drink else R.string.type_snack)
    return when (taste) {
        Taste.SUCRE -> stringResource(R.string.category_format, typeLabel, stringResource(R.string.taste_sweet_lower))
        Taste.SALE -> stringResource(R.string.category_format, typeLabel, stringResource(R.string.taste_salty_lower))
        Taste.AUCUN -> typeLabel
    }
}
