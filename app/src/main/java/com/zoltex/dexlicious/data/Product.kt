package com.zoltex.dexlicious.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Locale

enum class ProductType { BOISSON, SNACK }

enum class Taste { SUCRE, SALE, AUCUN }

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["dexNumber"], unique = true),
        Index(value = ["barcode"], unique = true),
    ],
)
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dexNumber: Int,
    val barcode: String?,
    val name: String,
    val brand: String,
    val photoPath: String?,
    val rating: Int,
    val comment: String = "",
    val type: ProductType,
    val taste: Taste,
    val addedAt: Long,
    val fromOff: Boolean,
)

object Dex {
    private val firstMilestones = listOf(10, 25, 50, 100, 150, 200)

    fun format(number: Int): String = "#" + String.format(Locale.ROOT, "%03d", number)

    fun nextMilestone(count: Int): Int {
        firstMilestones.firstOrNull { it > count }?.let { return it }
        return (count / 100 + 1) * 100
    }

    private fun previousMilestone(count: Int): Int {
        if (count < firstMilestones.first()) return 0
        firstMilestones.lastOrNull { it <= count && count < 200 }?.let { return it }
        return count / 100 * 100
    }

    fun isMilestone(count: Int): Boolean = count > 0 && previousMilestone(count) == count

    fun allocate(next: Int): Pair<Int, Int> = next to next + 1

    fun release(next: Int, number: Int): Int = if (number == next - 1) number else next
}
