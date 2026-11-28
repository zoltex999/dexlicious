package com.zoltex.dexlicious.collection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.data.ProductType
import com.zoltex.dexlicious.data.Taste
import com.zoltex.dexlicious.ui.components.CheckRow
import com.zoltex.dexlicious.ui.components.FullButton
import com.zoltex.dexlicious.ui.components.LabeledGroup
import com.zoltex.dexlicious.ui.components.RatingInput
import com.zoltex.dexlicious.ui.components.ToggleGrid
import com.zoltex.dexlicious.ui.components.ToggleItem
import com.zoltex.dexlicious.ui.components.pressable
import com.zoltex.dexlicious.ui.theme.Tokens
import com.zoltex.dexlicious.ui.theme.Type

@Composable
fun ColumnScope.FilterSheetContent(
    state: CollectionUiState,
    onUpdate: ((Filters) -> Filters) -> Unit,
    onReset: () -> Unit,
    onClose: () -> Unit,
) {
    val filters = state.filters
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BasicText(stringResource(R.string.filters), style = Type.Header, modifier = Modifier.weight(1f))
        BasicText(
            stringResource(R.string.reset),
            style = Type.Toggle.copy(color = Tokens.Muted),
            modifier = Modifier
                .heightIn(min = 44.dp)
                .pressable(onClick = onReset)
                .padding(horizontal = 4.dp, vertical = 12.dp),
        )
    }
    Column(
        Modifier
            .weight(1f, fill = false)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Tokens.Gap),
    ) {
        LabeledGroup(stringResource(R.string.filter_type)) {
            ToggleGrid(
                listOf(
                    ToggleItem(stringResource(R.string.filter_drinks), ProductType.BOISSON in filters.types) {
                        onUpdate { it.copy(types = it.types.toggle(ProductType.BOISSON)) }
                    },
                    ToggleItem(stringResource(R.string.filter_snacks), ProductType.SNACK in filters.types) {
                        onUpdate { it.copy(types = it.types.toggle(ProductType.SNACK)) }
                    },
                ),
            )
        }
        LabeledGroup(stringResource(R.string.filter_taste)) {
            ToggleGrid(
                listOf(
                    ToggleItem(stringResource(R.string.taste_sweet), Taste.SUCRE in filters.tastes) {
                        onUpdate { it.copy(tastes = it.tastes.toggle(Taste.SUCRE)) }
                    },
                    ToggleItem(stringResource(R.string.taste_salty), Taste.SALE in filters.tastes) {
                        onUpdate { it.copy(tastes = it.tastes.toggle(Taste.SALE)) }
                    },
                ),
            )
        }
        LabeledGroup(stringResource(R.string.filter_min_rating)) {
            RatingInput(
                rating = filters.minRating,
                size = 24.dp,
                gap = 0.dp,
                onRate = { value -> onUpdate { it.copy(minRating = if (it.minRating == value) 0 else value) } },
            )
        }
        LabeledGroup(stringResource(R.string.filter_sort)) {
            ToggleGrid(
                listOf(
                    ToggleItem(stringResource(R.string.sort_recent), filters.sort == SortOrder.RECENT) {
                        onUpdate { it.copy(sort = SortOrder.RECENT) }
                    },
                    ToggleItem(stringResource(R.string.sort_oldest), filters.sort == SortOrder.OLDEST) {
                        onUpdate { it.copy(sort = SortOrder.OLDEST) }
                    },
                    ToggleItem(stringResource(R.string.sort_best), filters.sort == SortOrder.BEST) {
                        onUpdate { it.copy(sort = SortOrder.BEST) }
                    },
                ),
            )
        }
        if (state.brands.isNotEmpty()) {
            LabeledGroup(stringResource(R.string.filter_brand)) {
                Column {
                    state.brands.forEach { brand ->
                        CheckRow(brand.brand, brand.count, brand.brand in filters.brands) {
                            onUpdate { it.copy(brands = it.brands.toggle(brand.brand)) }
                        }
                    }
                }
            }
        }
    }
    val count = state.visible.size
    FullButton(
        stringResource(if (count <= 1) R.string.show_one else R.string.show_many, count),
        onClose,
    )
}

private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value
