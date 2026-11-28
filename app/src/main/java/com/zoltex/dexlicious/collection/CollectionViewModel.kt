package com.zoltex.dexlicious.collection

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zoltex.dexlicious.DexApplication
import com.zoltex.dexlicious.data.AccentColor
import com.zoltex.dexlicious.data.CardSize
import com.zoltex.dexlicious.data.Layout
import com.zoltex.dexlicious.data.Product
import com.zoltex.dexlicious.data.ProductRepository
import com.zoltex.dexlicious.data.ProductType
import com.zoltex.dexlicious.data.Settings
import com.zoltex.dexlicious.data.SettingsStore
import com.zoltex.dexlicious.data.Taste
import com.zoltex.dexlicious.data.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer

enum class SortOrder { RECENT, OLDEST, BEST }

data class Filters(
    val types: Set<ProductType> = emptySet(),
    val tastes: Set<Taste> = emptySet(),
    val minRating: Int = 0,
    val sort: SortOrder = SortOrder.RECENT,
    val brands: Set<String> = emptySet(),
) {
    val active: Boolean
        get() = types.isNotEmpty() || tastes.isNotEmpty() || minRating > 0 || brands.isNotEmpty()
}

data class BrandCount(val brand: String, val count: Int)

object CollectionFilter {
    private val marks = Regex("\\p{Mn}+")

    fun apply(products: List<Product>, query: String, filters: Filters): List<Product> {
        val needle = query.trim().fold()
        val filtered = products.filter { product ->
            (needle.isEmpty() || product.name.fold().contains(needle) || product.brand.fold().contains(needle)) &&
                (filters.types.isEmpty() || product.type in filters.types) &&
                (filters.tastes.isEmpty() || product.taste in filters.tastes) &&
                product.rating >= filters.minRating &&
                (filters.brands.isEmpty() || product.brand in filters.brands)
        }
        return when (filters.sort) {
            SortOrder.RECENT -> filtered.sortedWith(compareByDescending<Product> { it.addedAt }.thenByDescending { it.dexNumber })
            SortOrder.OLDEST -> filtered.sortedWith(compareBy<Product> { it.addedAt }.thenBy { it.dexNumber })
            SortOrder.BEST -> filtered.sortedWith(
                compareByDescending<Product> { it.rating }.thenByDescending { it.addedAt }.thenByDescending { it.dexNumber },
            )
        }
    }

    fun brands(products: List<Product>): List<BrandCount> =
        products.asSequence()
            .map { it.brand.trim() }
            .filter { it.isNotEmpty() }
            .groupingBy { it }
            .eachCount()
            .map { BrandCount(it.key, it.value) }
            .sortedWith(compareByDescending<BrandCount> { it.count }.thenBy { it.brand.lowercase() })

    private fun String.fold(): String =
        Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(marks, "")
}

data class CollectionUiState(
    val loaded: Boolean = false,
    val total: Int = 0,
    val visible: List<Product> = emptyList(),
    val latest: List<Product> = emptyList(),
    val brands: List<BrandCount> = emptyList(),
    val query: String = "",
    val filters: Filters = Filters(),
    val settings: Settings = Settings(),
)

class CollectionViewModel(
    private val repository: ProductRepository,
    private val settingsStore: SettingsStore,
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val filters = MutableStateFlow(Filters())

    private val _deleted = MutableStateFlow<Product?>(null)
    val deleted: StateFlow<Product?> = _deleted.asStateFlow()
    private var deleteJob: Job? = null

    val state: StateFlow<CollectionUiState> = combine(
        repository.products,
        query,
        filters,
        settingsStore.settings,
    ) { products, q, f, s ->
        CollectionUiState(
            loaded = true,
            total = products.size,
            visible = CollectionFilter.apply(products, q, f),
            latest = products.take(3),
            brands = CollectionFilter.brands(products),
            query = q,
            filters = f,
            settings = s,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.Eagerly, CollectionUiState())

    fun product(id: Long): Flow<Product?> = repository.product(id)

    fun setQuery(value: String) {
        query.value = value
    }

    fun updateFilters(transform: (Filters) -> Filters) = filters.update(transform)

    fun resetFilters() {
        filters.value = Filters()
    }

    fun setLayout(layout: Layout) = viewModelScope.launch { settingsStore.setLayout(layout) }

    fun toggleLayout() = setLayout(if (state.value.settings.layout == Layout.GRID) Layout.LIST else Layout.GRID)

    fun setCardSize(size: CardSize) = viewModelScope.launch { settingsStore.setCardSize(size) }

    fun setVibration(value: Boolean) = viewModelScope.launch { settingsStore.setVibration(value) }

    fun setSound(value: Boolean) = viewModelScope.launch { settingsStore.setSound(value) }

    fun setOpenOnCamera(value: Boolean) = viewModelScope.launch { settingsStore.setOpenOnCamera(value) }

    fun setAccent(value: AccentColor) = viewModelScope.launch { settingsStore.setAccent(value) }

    fun setThemeMode(value: ThemeMode) = viewModelScope.launch { settingsStore.setThemeMode(value) }

    fun setRating(product: Product, rating: Int) = save(product.copy(rating = rating.coerceIn(1, 5)))

    fun setComment(product: Product, comment: String) = save(product.copy(comment = comment.trim()))

    fun setNameBrand(product: Product, name: String, brand: String) {
        if (name.isBlank()) return
        save(product.copy(name = name.trim(), brand = brand.trim()))
    }

    fun setCategory(product: Product, type: ProductType, taste: Taste) = save(product.copy(type = type, taste = taste))

    fun replacePhoto(id: Long, bitmap: Bitmap) = viewModelScope.launch { repository.replacePhoto(id, bitmap) }

    private fun save(product: Product) = viewModelScope.launch { repository.update(product) }

    fun delete(product: Product) {
        val previous = _deleted.value
        deleteJob?.cancel()
        if (previous != null) viewModelScope.launch { repository.purgePhoto(previous) }
        _deleted.value = product
        viewModelScope.launch { repository.remove(product) }
        deleteJob = viewModelScope.launch {
            delay(DELETE_UNDO_MS)
            _deleted.value = null
            repository.purgePhoto(product)
        }
    }

    fun undoDelete() {
        val product = _deleted.value ?: return
        deleteJob?.cancel()
        _deleted.value = null
        viewModelScope.launch { repository.restore(product) }
    }

    fun clearAll(onDone: () -> Unit) {
        deleteJob?.cancel()
        _deleted.value = null
        viewModelScope.launch {
            repository.clearAll()
            filters.value = Filters()
            query.value = ""
            onDone()
        }
    }

    companion object {
        private const val DELETE_UNDO_MS = 5_000L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DexApplication
                CollectionViewModel(app.container.repository, app.container.settingsStore)
            }
        }
    }
}
