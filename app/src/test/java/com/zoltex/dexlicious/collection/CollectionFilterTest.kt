package com.zoltex.dexlicious.collection

import com.zoltex.dexlicious.data.Product
import com.zoltex.dexlicious.data.ProductType
import com.zoltex.dexlicious.data.Taste
import org.junit.Assert.assertEquals
import org.junit.Test

class CollectionFilterTest {
    private fun product(dex: Int, name: String, brand: String, rating: Int, type: ProductType, taste: Taste, addedAt: Long) =
        Product(
            id = dex.toLong(),
            dexNumber = dex,
            barcode = null,
            name = name,
            brand = brand,
            photoPath = null,
            rating = rating,
            type = type,
            taste = taste,
            addedAt = addedAt,
            fromOff = false,
        )

    private val items = listOf(
        product(1, "Thé froid pêche", "Migros", 4, ProductType.BOISSON, Taste.SUCRE, 100),
        product(2, "Chips paprika", "Zweifel", 5, ProductType.SNACK, Taste.SALE, 200),
        product(3, "Bretzels", "Migros", 3, ProductType.SNACK, Taste.SALE, 300),
        product(4, "Biscuit chocolat", "Migros", 5, ProductType.SNACK, Taste.SUCRE, 400),
        product(5, "Eau pétillante", "Henniez", 2, ProductType.BOISSON, Taste.AUCUN, 500),
    )

    private fun ids(list: List<Product>) = list.map { it.dexNumber }

    @Test
    fun defaultIsMostRecentFirst() {
        assertEquals(listOf(5, 4, 3, 2, 1), ids(CollectionFilter.apply(items, "", Filters())))
    }

    @Test
    fun oldestAndBestRatedSorts() {
        assertEquals(listOf(1, 2, 3, 4, 5), ids(CollectionFilter.apply(items, "", Filters(sort = SortOrder.OLDEST))))
        assertEquals(listOf(4, 2, 1, 3, 5), ids(CollectionFilter.apply(items, "", Filters(sort = SortOrder.BEST))))
    }

    @Test
    fun searchMatchesNameOrBrandIgnoringCaseAndAccents() {
        assertEquals(listOf(1), ids(CollectionFilter.apply(items, "THE FROID", Filters())))
        assertEquals(listOf(4, 3, 1), ids(CollectionFilter.apply(items, "migros", Filters())))
        assertEquals(listOf(5), ids(CollectionFilter.apply(items, "petil", Filters())))
    }

    @Test
    fun filtersAndSearchAreIntersected() {
        val filters = Filters(
            types = setOf(ProductType.SNACK),
            tastes = setOf(Taste.SUCRE, Taste.SALE),
            minRating = 4,
            brands = setOf("Migros", "Zweifel"),
            sort = SortOrder.OLDEST,
        )
        assertEquals(listOf(2, 4), ids(CollectionFilter.apply(items, "", filters)))
        assertEquals(listOf(4), ids(CollectionFilter.apply(items, "migros", filters)))
        assertEquals(emptyList<Int>(), ids(CollectionFilter.apply(items, "henniez", filters)))
    }

    @Test
    fun activeFlagIgnoresSort() {
        assertEquals(false, Filters(sort = SortOrder.BEST).active)
        assertEquals(true, Filters(minRating = 1).active)
    }

    @Test
    fun brandsAreCountedAndSorted() {
        val brands = CollectionFilter.brands(items)
        assertEquals(listOf("Migros" to 3, "Henniez" to 1, "Zweifel" to 1), brands.map { it.brand to it.count })
    }
}
