package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BrandEntity::class,
        BottleEntity::class,
        ConsumptionLogEntity::class,
        StockHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BarkeepDatabase : RoomDatabase() {
    abstract fun barkeepDao(): BarkeepDao

    companion object {
        @Volatile
        private var INSTANCE: BarkeepDatabase? = null

        fun getInstance(context: Context): BarkeepDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(appContext: Context): BarkeepDatabase {
            return Room.databaseBuilder(
                appContext,
                BarkeepDatabase::class.java,
                "barkeep_inventory.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val instance = INSTANCE ?: return@launch
                            if (instance.barkeepDao().getAllBrandsOnce().isEmpty()) {
                                instance.barkeepDao().insertBrands(PopularBrandsCatalog.initialBrands)
                            }
                        }
                    }
                })
                .build()
        }
    }
}
