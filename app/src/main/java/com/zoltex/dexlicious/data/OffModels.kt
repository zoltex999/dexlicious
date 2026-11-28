package com.zoltex.dexlicious.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class OffResponse(
    val status: Int = 0,
    val product: OffProduct? = null,
)

@Serializable
data class OffProduct(
    val code: String? = null,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("product_name_fr") val productNameFr: String? = null,
    @SerialName("product_name_en") val productNameEn: String? = null,
    @SerialName("product_name_de") val productNameDe: String? = null,
    val brands: String? = null,
    @SerialName("image_front_url") val imageFrontUrl: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("categories_tags") val categoriesTags: List<String> = emptyList(),
)

data class OffFound(
    val barcode: String,
    val name: String,
    val brand: String,
    val imageUrl: String?,
    val type: ProductType,
    val taste: Taste,
)

sealed interface OffResult {
    data class Found(val product: OffFound) : OffResult
    data object NotFound : OffResult
    data object NoConnection : OffResult
}

object OffParser {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    fun parse(barcode: String, body: String, language: String = "fr"): OffResult {
        val response = runCatching { json.decodeFromString(OffResponse.serializer(), body) }.getOrNull()
            ?: return OffResult.NotFound
        val product = response.product
        if (response.status != 1 || product == null) return OffResult.NotFound
        return OffResult.Found(product.toFound(barcode, language))
    }

    private fun OffProduct.toFound(barcode: String, language: String): OffFound {
        val localized = when (language) {
            "en" -> productNameEn
            "de" -> productNameDe
            else -> productNameFr
        }
        val name = listOf(localized, productName, productNameFr, productNameEn, productNameDe)
            .firstNotNullOfOrNull { it?.trim()?.takeIf(String::isNotEmpty) }
            .orEmpty()
        val brand = brands?.split(",")?.firstOrNull()?.trim().orEmpty()
        val image = imageFrontUrl?.takeIf { it.isNotBlank() } ?: imageUrl?.takeIf { it.isNotBlank() }
        return OffFound(
            barcode = barcode,
            name = name,
            brand = brand,
            imageUrl = image,
            type = CategoryMapper.type(categoriesTags),
            taste = CategoryMapper.taste(categoriesTags),
        )
    }
}
