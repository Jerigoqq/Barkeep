package com.example.data.repository

import com.example.ai.BottleScanResult
import com.example.data.local.BarkeepDao
import com.example.data.local.BottleEntity
import com.example.data.local.BrandEntity
import com.example.data.local.ConsumptionLogEntity
import com.example.data.local.PopularBrandsCatalog
import com.example.data.local.StockHistoryEntity
import com.example.data.model.AlcoholCategory
import com.example.data.model.ConfidenceLevel
import com.example.data.model.StockEventType
import kotlinx.coroutines.flow.Flow

class BarkeepRepository(private val dao: BarkeepDao) {

    val allBrands: Flow<List<BrandEntity>> = dao.observeAllBrands()
    val allBottles: Flow<List<BottleEntity>> = dao.observeAllBottles()
    val recentlyScannedBottles: Flow<List<BottleEntity>> = dao.observeRecentlyScannedBottles()
    val consumptionLogs: Flow<List<ConsumptionLogEntity>> = dao.observeConsumptionLogs()
    val stockHistory: Flow<List<StockHistoryEntity>> = dao.observeAllStockHistory()

    fun observeHistoryForBottle(bottleId: Long): Flow<List<StockHistoryEntity>> =
        dao.observeStockHistoryForBottle(bottleId)

    suspend fun ensurePopularBrandsSeeded() {
        if (dao.getAllBrandsOnce().isEmpty()) {
            dao.insertBrands(PopularBrandsCatalog.initialBrands)
        }
    }

    suspend fun addCustomBrand(
        name: String,
        productName: String,
        category: AlcoholCategory,
        defaultSizeMl: Int
    ): Long {
        val brand = BrandEntity(
            name = name.trim(),
            productName = productName.trim(),
            category = category.name,
            defaultSizeMl = defaultSizeMl,
            isCustom = true,
            createdAt = System.currentTimeMillis()
        )
        return dao.insertBrand(brand)
    }

    suspend fun deleteBrand(brand: BrandEntity) {
        if (brand.isCustom) {
            dao.deleteBrand(brand)
        }
    }

    suspend fun saveBottleFromScan(
        brandName: String,
        productName: String,
        category: AlcoholCategory,
        bottleSizeMl: Int,
        remainingMl: Int,
        isOpened: Boolean,
        purchasePrice: Double,
        minStockMl: Int,
        photoPath: String?,
        confidence: ConfidenceLevel,
        notes: String
    ): Long {
        val now = System.currentTimeMillis()
        val existing = dao.findMatchingBottle(brandName.trim(), bottleSizeMl)
        val clampedRemaining = remainingMl.coerceIn(0, bottleSizeMl)

        return if (existing != null) {
            val delta = clampedRemaining - existing.remainingMl
            val updated = existing.copy(
                productName = productName.ifBlank { existing.productName },
                category = category.name,
                remainingMl = clampedRemaining,
                isOpened = isOpened || clampedRemaining < bottleSizeMl,
                purchasePrice = if (purchasePrice > 0.0) purchasePrice else existing.purchasePrice,
                minStockMl = minStockMl,
                photoPath = photoPath ?: existing.photoPath,
                lastScanConfidence = confidence.name,
                lastScannedAt = now,
                notes = notes.ifBlank { existing.notes },
                updatedAt = now
            )
            dao.updateBottle(updated)
            dao.insertStockHistory(
                StockHistoryEntity(
                    bottleId = existing.id,
                    brandName = updated.brandName,
                    productName = updated.productName,
                    category = updated.category,
                    eventType = StockEventType.SCAN.name,
                    deltaMl = delta,
                    quantityUnits = 1,
                    confidence = confidence.name,
                    notes = "Scanned ${clampedRemaining} ml (${updated.remainingPercentage}% remaining)",
                    timestamp = now
                )
            )
            existing.id
        } else {
            val newBottle = BottleEntity(
                brandName = brandName.trim(),
                productName = productName.trim(),
                category = category.name,
                bottleSizeMl = bottleSizeMl,
                remainingMl = clampedRemaining,
                isOpened = isOpened || clampedRemaining < bottleSizeMl,
                unopenedCount = 0,
                purchasePrice = purchasePrice,
                minStockMl = minStockMl,
                photoPath = photoPath,
                lastScanConfidence = confidence.name,
                lastScannedAt = now,
                notes = notes.trim(),
                createdAt = now,
                updatedAt = now
            )
            val id = dao.insertBottle(newBottle)
            dao.insertStockHistory(
                StockHistoryEntity(
                    bottleId = id,
                    brandName = newBottle.brandName,
                    productName = newBottle.productName,
                    category = newBottle.category,
                    eventType = StockEventType.SCAN.name,
                    deltaMl = clampedRemaining,
                    quantityUnits = 1,
                    purchaseAmount = purchasePrice,
                    confidence = confidence.name,
                    notes = "Added via AI scan (${clampedRemaining} ml / ${bottleSizeMl} ml)",
                    timestamp = now
                )
            )
            id
        }
    }

    suspend fun saveBottleManually(
        existingId: Long? = null,
        brandName: String,
        productName: String,
        category: AlcoholCategory,
        bottleSizeMl: Int,
        remainingMl: Int,
        isOpened: Boolean,
        unopenedCount: Int,
        purchasePrice: Double,
        minStockMl: Int,
        photoPath: String?,
        notes: String
    ): Long {
        val now = System.currentTimeMillis()
        val clampedRemaining = remainingMl.coerceIn(0, bottleSizeMl)
        val safeUnopened = unopenedCount.coerceAtLeast(0)

        if (existingId != null) {
            val existing = dao.getBottleById(existingId)
            if (existing != null) {
                val delta = (clampedRemaining + safeUnopened * bottleSizeMl) - existing.totalRemainingMl
                val updated = existing.copy(
                    brandName = brandName.trim(),
                    productName = productName.trim(),
                    category = category.name,
                    bottleSizeMl = bottleSizeMl,
                    remainingMl = clampedRemaining,
                    isOpened = isOpened,
                    unopenedCount = safeUnopened,
                    purchasePrice = purchasePrice,
                    minStockMl = minStockMl,
                    photoPath = photoPath ?: existing.photoPath,
                    notes = notes.trim(),
                    updatedAt = now
                )
                dao.updateBottle(updated)
                dao.insertStockHistory(
                    StockHistoryEntity(
                        bottleId = existing.id,
                        brandName = updated.brandName,
                        productName = updated.productName,
                        category = updated.category,
                        eventType = StockEventType.ADJUSTMENT.name,
                        deltaMl = delta,
                        notes = "Updated details (${clampedRemaining} ml active, $safeUnopened sealed)",
                        timestamp = now
                    )
                )
                return existing.id
            }
        }

        val bottle = BottleEntity(
            brandName = brandName.trim(),
            productName = productName.trim(),
            category = category.name,
            bottleSizeMl = bottleSizeMl,
            remainingMl = clampedRemaining,
            isOpened = isOpened,
            unopenedCount = safeUnopened,
            purchasePrice = purchasePrice,
            minStockMl = minStockMl,
            photoPath = photoPath,
            notes = notes.trim(),
            createdAt = now,
            updatedAt = now
        )
        val id = dao.insertBottle(bottle)
        dao.insertStockHistory(
            StockHistoryEntity(
                bottleId = id,
                brandName = bottle.brandName,
                productName = bottle.productName,
                category = bottle.category,
                eventType = StockEventType.CREATED.name,
                deltaMl = bottle.totalRemainingMl,
                quantityUnits = bottle.totalBottlesInStock,
                purchaseAmount = purchasePrice * bottle.totalBottlesInStock,
                notes = "Added manually ($bottleSizeMl ml, $safeUnopened sealed)",
                timestamp = now
            )
        )
        return id
    }

    suspend fun deleteBottle(bottle: BottleEntity) {
        dao.deleteBottle(bottle)
    }

    suspend fun recordConsumption(bottleId: Long, consumedMl: Int, notes: String): Result<Unit> {
        if (consumedMl <= 0) return Result.failure(IllegalArgumentException("Enter a positive quantity in ml."))
        val bottle = dao.getBottleById(bottleId)
            ?: return Result.failure(IllegalStateException("Bottle not found."))

        val now = System.currentTimeMillis()
        var currentRemaining = bottle.remainingMl
        var currentUnopened = bottle.unopenedCount
        var actualConsumed = 0

        if (consumedMl <= currentRemaining) {
            currentRemaining -= consumedMl
            actualConsumed = consumedMl
        } else {
            // Drain current bottle and crack sealed bottles if available
            var needed = consumedMl - currentRemaining
            actualConsumed = currentRemaining
            currentRemaining = 0
            while (needed > 0 && currentUnopened > 0) {
                currentUnopened -= 1
                val take = minOf(needed, bottle.bottleSizeMl)
                currentRemaining = bottle.bottleSizeMl - take
                actualConsumed += take
                needed -= take
            }
        }

        if (actualConsumed <= 0) {
            return Result.failure(IllegalStateException("No remaining liquid left in this bottle."))
        }

        val updated = bottle.copy(
            remainingMl = currentRemaining,
            unopenedCount = currentUnopened,
            isOpened = true,
            updatedAt = now
        )
        dao.updateBottle(updated)

        dao.insertConsumptionLog(
            ConsumptionLogEntity(
                bottleId = bottle.id,
                brandName = bottle.brandName,
                productName = bottle.productName,
                category = bottle.category,
                consumedMl = actualConsumed,
                notes = notes.trim(),
                timestamp = now
            )
        )

        dao.insertStockHistory(
            StockHistoryEntity(
                bottleId = bottle.id,
                brandName = bottle.brandName,
                productName = bottle.productName,
                category = bottle.category,
                eventType = StockEventType.CONSUMPTION.name,
                deltaMl = -actualConsumed,
                notes = notes.trim().ifEmpty { "Poured $actualConsumed ml" },
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun recordPurchase(
        bottleId: Long,
        unitsPurchased: Int,
        unitPrice: Double,
        notes: String
    ): Result<Unit> {
        if (unitsPurchased <= 0) return Result.failure(IllegalArgumentException("Units must be at least 1."))
        val bottle = dao.getBottleById(bottleId)
            ?: return Result.failure(IllegalStateException("Bottle not found."))

        val now = System.currentTimeMillis()
        val addedMl = unitsPurchased * bottle.bottleSizeMl
        val newUnopened = bottle.unopenedCount + unitsPurchased
        val updated = bottle.copy(
            unopenedCount = newUnopened,
            purchasePrice = if (unitPrice > 0.0) unitPrice else bottle.purchasePrice,
            updatedAt = now
        )
        dao.updateBottle(updated)

        dao.insertStockHistory(
            StockHistoryEntity(
                bottleId = bottle.id,
                brandName = bottle.brandName,
                productName = bottle.productName,
                category = bottle.category,
                eventType = StockEventType.PURCHASE.name,
                deltaMl = addedMl,
                quantityUnits = unitsPurchased,
                purchaseAmount = unitPrice * unitsPurchased,
                notes = notes.trim().ifEmpty { "Purchased $unitsPurchased × ${bottle.bottleSizeMl} ml" },
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun openSealedBottle(bottleId: Long): Result<Unit> {
        val bottle = dao.getBottleById(bottleId)
            ?: return Result.failure(IllegalStateException("Bottle not found."))
        if (bottle.unopenedCount <= 0) {
            return Result.failure(IllegalStateException("No sealed backup bottles available."))
        }
        val now = System.currentTimeMillis()
        val updated = bottle.copy(
            remainingMl = bottle.bottleSizeMl,
            isOpened = true,
            unopenedCount = bottle.unopenedCount - 1,
            updatedAt = now
        )
        dao.updateBottle(updated)
        dao.insertStockHistory(
            StockHistoryEntity(
                bottleId = bottle.id,
                brandName = bottle.brandName,
                productName = bottle.productName,
                category = bottle.category,
                eventType = StockEventType.OPENED_NEW.name,
                deltaMl = 0,
                quantityUnits = 1,
                notes = "Opened a sealed ${bottle.bottleSizeMl} ml bottle",
                timestamp = now
            )
        )
        return Result.success(Unit)
    }

    suspend fun loadSampleInventory() {
        val now = System.currentTimeMillis()
        val dayMs = 24L * 60L * 60L * 1000L

        val samples = listOf(
            BottleEntity(
                brandName = "Johnnie Walker Black Label",
                category = AlcoholCategory.WHISKY.name,
                bottleSizeMl = 750,
                remainingMl = 480,
                isOpened = true,
                unopenedCount = 2,
                purchasePrice = 3400.0,
                minStockMl = 750,
                lastScanConfidence = ConfidenceLevel.HIGH.name,
                lastScannedAt = now - 2 * 3600_000L,
                notes = "Main speed rail whisky",
                createdAt = now - 7 * dayMs,
                updatedAt = now - 2 * 3600_000L
            ),
            BottleEntity(
                brandName = "Grey Goose",
                category = AlcoholCategory.VODKA.name,
                bottleSizeMl = 750,
                remainingMl = 210,
                isOpened = true,
                unopenedCount = 0,
                purchasePrice = 4200.0,
                minStockMl = 500,
                lastScanConfidence = ConfidenceLevel.HIGH.name,
                lastScannedAt = now - 5 * 3600_000L,
                notes = "VIP bottle service",
                createdAt = now - 10 * dayMs,
                updatedAt = now - 5 * 3600_000L
            ),
            BottleEntity(
                brandName = "Bombay Sapphire",
                category = AlcoholCategory.GIN.name,
                bottleSizeMl = 1000,
                remainingMl = 680,
                isOpened = true,
                unopenedCount = 1,
                purchasePrice = 2850.0,
                minStockMl = 750,
                lastScanConfidence = ConfidenceLevel.MEDIUM.name,
                lastScannedAt = now - 20 * 3600_000L,
                notes = "House G&T pour",
                createdAt = now - 12 * dayMs,
                updatedAt = now - 20 * 3600_000L
            ),
            BottleEntity(
                brandName = "Old Monk",
                category = AlcoholCategory.RUM.name,
                bottleSizeMl = 750,
                remainingMl = 590,
                isOpened = true,
                unopenedCount = 4,
                purchasePrice = 850.0,
                minStockMl = 1000,
                lastScanConfidence = ConfidenceLevel.LOW.name,
                lastScannedAt = now - 26 * 3600_000L,
                notes = "Dark opaque bottle — verify manually",
                createdAt = now - 14 * dayMs,
                updatedAt = now - 26 * 3600_000L
            ),
            BottleEntity(
                brandName = "Don Julio",
                productName = "Blanco",
                category = AlcoholCategory.TEQUILA.name,
                bottleSizeMl = 750,
                remainingMl = 150,
                isOpened = true,
                unopenedCount = 0,
                purchasePrice = 6200.0,
                minStockMl = 500,
                lastScanConfidence = ConfidenceLevel.MEDIUM.name,
                lastScannedAt = now - 30 * 3600_000L,
                notes = "Low stock — reorder soon",
                createdAt = now - 8 * dayMs,
                updatedAt = now - 30 * 3600_000L
            ),
            BottleEntity(
                brandName = "Moët & Chandon",
                productName = "Impérial Brut",
                category = AlcoholCategory.WINE_SPARKLING.name,
                bottleSizeMl = 750,
                remainingMl = 750,
                isOpened = false,
                unopenedCount = 3,
                purchasePrice = 7500.0,
                minStockMl = 1500,
                notes = "Chilled cellar rack",
                createdAt = now - 6 * dayMs,
                updatedAt = now - 6 * dayMs
            ),
            BottleEntity(
                brandName = "Corona",
                category = AlcoholCategory.BEER.name,
                bottleSizeMl = 500,
                remainingMl = 500,
                isOpened = false,
                unopenedCount = 11,
                purchasePrice = 240.0,
                minStockMl = 3000,
                notes = "Draft & bottle fridge",
                createdAt = now - 3 * dayMs,
                updatedAt = now - 3 * dayMs
            )
        )

        val insertedIds = samples.map { dao.insertBottle(it) to it }
        insertedIds.forEach { (id, bottle) ->
            dao.insertStockHistory(
                StockHistoryEntity(
                    bottleId = id,
                    brandName = bottle.brandName,
                    productName = bottle.productName,
                    category = bottle.category,
                    eventType = StockEventType.PURCHASE.name,
                    deltaMl = bottle.totalBottlesInStock * bottle.bottleSizeMl,
                    quantityUnits = bottle.totalBottlesInStock,
                    purchaseAmount = bottle.purchasePrice * bottle.totalBottlesInStock,
                    notes = "Initial bar stock",
                    timestamp = bottle.createdAt
                )
            )
            if (bottle.lastScannedAt != null) {
                dao.insertStockHistory(
                    StockHistoryEntity(
                        bottleId = id,
                        brandName = bottle.brandName,
                        productName = bottle.productName,
                        category = bottle.category,
                        eventType = StockEventType.SCAN.name,
                        deltaMl = -(bottle.bottleSizeMl - bottle.remainingMl),
                        confidence = bottle.lastScanConfidence,
                        notes = "Bottle scan (${bottle.remainingMl} ml / ${bottle.remainingPercentage}%)",
                        timestamp = bottle.lastScannedAt
                    )
                )
            }
        }

        val samplePours = listOf(
            Triple(insertedIds[0], 180, now - 2 * 3600_000L),
            Triple(insertedIds[1], 240, now - 4 * 3600_000L),
            Triple(insertedIds[2], 120, now - 6 * 3600_000L),
            Triple(insertedIds[0], 270, now - 1 * dayMs),
            Triple(insertedIds[4], 300, now - 2 * dayMs),
            Triple(insertedIds[3], 160, now - 3 * dayMs),
            Triple(insertedIds[1], 300, now - 5 * dayMs),
            Triple(insertedIds[2], 200, now - 6 * dayMs)
        )
        samplePours.forEach { (pair, ml, ts) ->
            val (id, b) = pair
            dao.insertConsumptionLog(
                ConsumptionLogEntity(
                    bottleId = id,
                    brandName = b.brandName,
                    productName = b.productName,
                    category = b.category,
                    consumedMl = ml,
                    notes = "Bar service",
                    timestamp = ts
                )
            )
        }
    }

    suspend fun clearInventoryData() {
        dao.deleteAllConsumptionLogs()
        dao.deleteAllStockHistory()
        dao.deleteAllBottles()
    }
}
