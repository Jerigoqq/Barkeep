package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.barSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "barkeep_settings"
)

data class BarSettings(
    val barName: String = "Midnight Lounge",
    val currencySymbol: String = "₹",
    val defaultMinStockMl: Int = 750
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val BAR_NAME = stringPreferencesKey("bar_name")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val DEFAULT_MIN_STOCK_ML = intPreferencesKey("default_min_stock_ml")
    }

    val settingsFlow: Flow<BarSettings> = context.barSettingsDataStore.data.map { prefs ->
        BarSettings(
            barName = prefs[Keys.BAR_NAME] ?: "Midnight Lounge",
            currencySymbol = prefs[Keys.CURRENCY_SYMBOL] ?: "₹",
            defaultMinStockMl = prefs[Keys.DEFAULT_MIN_STOCK_ML] ?: 750
        )
    }

    suspend fun updateBarName(name: String) {
        context.barSettingsDataStore.edit { prefs ->
            prefs[Keys.BAR_NAME] = name.trim().ifEmpty { "Midnight Lounge" }
        }
    }

    suspend fun updateCurrency(symbol: String) {
        context.barSettingsDataStore.edit { prefs ->
            prefs[Keys.CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun updateDefaultMinStock(minStockMl: Int) {
        context.barSettingsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_MIN_STOCK_ML] = minStockMl.coerceAtLeast(100)
        }
    }
}
