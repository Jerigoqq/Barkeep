package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.AlcoholCategory
import kotlin.math.roundToInt

@Entity(tableName = "brands")
data class BrandEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val productName: String = "",
    val category: String,
    val defaultSizeMl: Int = 750,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bottles")
data class BottleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brandName: String,
    val productName: String = "",
    val category: String,
    val bottleSizeMl: Int = 750,
    val remainingMl: Int = 750,
    val isOpened: Boolean = false,
    val unopenedCount: Int = 0,
    val purchasePrice: Double = 0.0,
    val minStockMl: Int = 750,
    val photoPath: String? = null,
    val lastScanConfidence: String? = null,
    val lastScannedAt: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val displayTitle: String
        get() = if (productName.isNotBlank() && !productName.equals(brandName, ignoreCase = true)) {
            "$brandName $productName"
        } else {
            brandName
        }

    val categoryEnum: AlcoholCategory
        get() = AlcoholCategory.fromString(category)

    val remainingPercentage: Int
        get() = if (bottleSizeMl > 0) {
            ((remainingMl.toFloat() / bottleSizeMl.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            0
        }

    val consumedMl: Int
        get() = (bottleSizeMl - remainingMl).coerceAtLeast(0)

    val totalRemainingMl: Int
        get() = remainingMl.coerceAtLeast(0) + (unopenedCount.coerceAtLeast(0) * bottleSizeMl)

    val totalBottlesInStock: Int
        get() = (if (remainingMl > 0 || !isOpened) 1 else 0) + unopenedCount.coerceAtLeast(0)

    val isLowStock: Boolean
        get() = totalRemainingMl <= minStockMl

    val estimatedValue: Double
        get() = if (bottleSizeMl > 0 && purchasePrice > 0.0) {
            purchasePrice * (totalRemainingMl.toDouble() / bottleSizeMl.toDouble())
        } else {
            0.0
        }
}

@Entity(tableName = "consumption_logs")
data class ConsumptionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bottleId: Long,
    val brandName: String,
    val productName: String = "",
    val category: String,
    val consumedMl: Int,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "stock_history")
data class StockHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bottleId: Long,
    val brandName: String,
    val productName: String = "",
    val category: String,
    val eventType: String,
    val deltaMl: Int = 0,
    val quantityUnits: Int = 0,
    val purchaseAmount: Double = 0.0,
    val confidence: String? = null,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
