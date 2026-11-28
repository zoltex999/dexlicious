package com.zoltex.dexlicious.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OffParserTest {
    private fun fixture(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource("off/$name")).readText()

    @Test
    fun parsesFoundProduct() {
        val result = OffParser.parse("5449000000996", fixture("found.json"))
        assertTrue(result is OffResult.Found)
        val product = (result as OffResult.Found).product
        assertEquals("Coca-Cola en canette", product.name)
        assertEquals("Coca-Cola", product.brand)
        assertEquals("https://images.openfoodfacts.org/images/products/544/900/000/0996/front_en.1035.400.jpg", product.imageUrl)
        assertEquals(ProductType.BOISSON, product.type)
        assertEquals(Taste.SUCRE, product.taste)
        assertEquals("5449000000996", product.barcode)
    }

    @Test
    fun parsesFoundProductWithoutName() {
        val result = OffParser.parse("7610095131003", fixture("found_no_name.json"))
        assertTrue(result is OffResult.Found)
        val product = (result as OffResult.Found).product
        assertEquals("", product.name)
        assertEquals("Zweifel", product.brand)
        assertEquals("https://images.openfoodfacts.org/images/products/761/009/513/1003/image.jpg", product.imageUrl)
        assertEquals(Taste.SALE, product.taste)
    }

    @Test
    fun fallsBackToProductNameAndFirstBrand() {
        val body = """{"status":1,"product":{"product_name":" Poppits ","product_name_fr":"  ","brands":" Zweifel , Migros","categories_tags":[]}}"""
        val product = (OffParser.parse("1", body) as OffResult.Found).product
        assertEquals("Poppits", product.name)
        assertEquals("Zweifel", product.brand)
        assertNull(product.imageUrl)
    }

    @Test
    fun picksNameInAppLanguage() {
        val body = """{"status":1,"product":{"product_name":"Ice Tea","product_name_fr":"Thé glacé","product_name_de":"Eistee","categories_tags":[]}}"""
        assertEquals("Eistee", (OffParser.parse("1", body, "de") as OffResult.Found).product.name)
        assertEquals("Thé glacé", (OffParser.parse("1", body, "fr") as OffResult.Found).product.name)
        assertEquals("Ice Tea", (OffParser.parse("1", body, "en") as OffResult.Found).product.name)
    }

    @Test
    fun parsesNotFound() {
        assertEquals(OffResult.NotFound, OffParser.parse("00000017", fixture("not_found.json")))
    }

    @Test
    fun invalidJsonIsNotFound() {
        assertEquals(OffResult.NotFound, OffParser.parse("1", "<html>"))
    }
}
