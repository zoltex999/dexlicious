package com.zoltex.dexlicious.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryMapperTest {
    @Test
    fun colaIsSweetBeverage() {
        val tags = listOf("en:beverages-and-beverages-preparations", "en:beverages", "en:sodas", "en:sweetened-beverages")
        assertEquals(ProductType.BOISSON, CategoryMapper.type(tags))
        assertEquals(Taste.SUCRE, CategoryMapper.taste(tags))
    }

    @Test
    fun crispsAreSaltySnack() {
        val tags = listOf("en:plant-based-foods-and-beverages", "en:snacks", "en:salty-snacks", "en:crisps")
        assertEquals(ProductType.SNACK, CategoryMapper.type(tags))
        assertEquals(Taste.SALE, CategoryMapper.taste(tags))
    }

    @Test
    fun beveragePreparationAloneIsNotBeverage() {
        assertEquals(ProductType.SNACK, CategoryMapper.type(listOf("en:beverages-and-beverages-preparations")))
    }

    @Test
    fun sweetSpreadIsSweet() {
        assertEquals(Taste.SUCRE, CategoryMapper.taste(listOf("en:spreads", "en:sweet-spreads")))
    }

    @Test
    fun unknownTagsGiveNoTaste() {
        val tags = listOf("en:breakfasts", "en:mueslis")
        assertEquals(ProductType.SNACK, CategoryMapper.type(tags))
        assertEquals(Taste.AUCUN, CategoryMapper.taste(tags))
        assertEquals(Taste.AUCUN, CategoryMapper.taste(emptyList()))
    }

    @Test
    fun sweetWinsOverSalty() {
        assertEquals(Taste.SUCRE, CategoryMapper.taste(listOf("en:crackers", "en:chocolates")))
    }
}
