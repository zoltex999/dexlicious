package com.zoltex.dexlicious.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class RoomSchemaTest {
    private val database = Json.parseToJsonElement(
        File("schemas/com.zoltex.dexlicious.data.AppDatabase/1.json").readText(),
    ).jsonObject.getValue("database").jsonObject

    @Test
    fun version1SchemaIsUnchanged() {
        assertEquals(1, database.getValue("version").jsonPrimitive.int)
        assertEquals("b1731da742362b2b9763db85e29fecb0", database.getValue("identityHash").jsonPrimitive.content)
    }

    @Test
    fun productsTableKeepsItsColumns() {
        val products = database.getValue("entities").jsonArray
            .map { it.jsonObject }
            .single { it.getValue("tableName").jsonPrimitive.content == "products" }
        val columns = products.getValue("fields").jsonArray.map { it.jsonObject.getValue("columnName").jsonPrimitive.content }
        assertEquals(
            listOf("id", "dexNumber", "barcode", "name", "brand", "photoPath", "rating", "comment", "type", "taste", "addedAt", "fromOff"),
            columns,
        )
    }
}
