package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BarkeepDao {

    // Brands
    @Query("SELECT * FROM brands ORDER BY isCustom DESC, category ASC, name ASC")
    fun observeAllBrands(): Flow<List<BrandEntity>>

    @Query("SELECT * FROM brands ORDER BY name ASC")
    suspend fun getAllBrandsOnce(): List<BrandEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrands(brands: List<BrandEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrand(brand: BrandEntity): Long

    @Delete
    suspend fun deleteBrand(brand: BrandEntity)

    // Bottles
    @Query("SELECT * FROM bottles ORDER BY updatedAt DESC")
    fun observeAllBottles(): Flow<List<BottleEntity>>

    @Query("SELECT * FROM bottles WHERE lastScannedAt IS NOT NULL ORDER BY lastScannedAt DESC LIMIT 10")
    fun observeRecentlyScannedBottles(): Flow<List<BottleEntity>>

    @Query("SELECT * FROM bottles WHERE id = :id")
    suspend fun getBottleById(id: Long): BottleEntity?

    @Query("SELECT * FROM bottles WHERE LOWER(brandName) = LOWER(:brandName) AND bottleSizeMl = :sizeMl LIMIT 1")
    suspend fun findMatchingBottle(brandName: String, sizeMl: Int): BottleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBottle(bottle: BottleEntity): Long

    @Update
    suspend fun updateBottle(bottle: BottleEntity)

    @Delete
    suspend fun deleteBottle(bottle: BottleEntity)

    @Query("DELETE FROM bottles")
    suspend fun deleteAllBottles()

    // Consumption logs
    @Query("SELECT * FROM consumption_logs ORDER BY timestamp DESC")
    fun observeConsumptionLogs(): Flow<List<ConsumptionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsumptionLog(log: ConsumptionLogEntity): Long

    @Query("DELETE FROM consumption_logs")
    suspend fun deleteAllConsumptionLogs()

    // Stock history
    @Query("SELECT * FROM stock_history ORDER BY timestamp DESC")
    fun observeAllStockHistory(): Flow<List<StockHistoryEntity>>

    @Query("SELECT * FROM stock_history WHERE bottleId = :bottleId ORDER BY timestamp DESC")
    fun observeStockHistoryForBottle(bottleId: Long): Flow<List<StockHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockHistory(history: StockHistoryEntity): Long

    @Query("DELETE FROM stock_history")
    suspend fun deleteAllStockHistory()
}
