package com.zoltex.dexlicious.data

object CategoryMapper {
    private const val BEVERAGES = "en:beverages"

    private val sweetTags = setOf(
        "en:sugary-snacks",
        "en:sweet-snacks",
        "en:chocolates",
        "en:confectioneries",
        "en:biscuits-and-cakes",
        "en:sodas",
        "en:sweetened-beverages",
        "en:sweet-spreads",
        "en:desserts",
    )

    private val saltyTags = setOf(
        "en:salty-snacks",
        "en:crisps",
        "en:chips-and-fries",
        "en:crackers",
        "en:appetizers",
    )

    fun type(tags: List<String>): ProductType =
        if (tags.any { it.trim().lowercase() == BEVERAGES }) ProductType.BOISSON else ProductType.SNACK

    fun taste(tags: List<String>): Taste {
        val normalized = tags.map { it.trim().lowercase() }
        return when {
            normalized.any { it in sweetTags } -> Taste.SUCRE
            normalized.any { it in saltyTags } -> Taste.SALE
            else -> Taste.AUCUN
        }
    }
}
