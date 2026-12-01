package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.BottleAiScanner
import com.example.ai.BottleScanResult
import com.example.ai.PlaceholderBottleAiScanner
import com.example.data.local.BarSettings
import com.example.data.local.BarkeepDatabase
import com.example.data.local.BottleEntity
import com.example.data.local.BrandEntity
import com.example.data.local.ConsumptionLogEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.StockHistoryEntity
import com.example.data.model.AlcoholCategory
import com.example.data.model.ConfidenceLevel
import com.example.data.repository.BarkeepRepository
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.roundToInt

data class DashboardStats(
    val totalBottlesInStock: Int = 0,
    val openedBottlesCount: Int = 0,
    val unopenedBottlesCount: Int = 0,
    val totalLitres: Double = 0.0,
    val totalBrandsInStock: Int = 0,
    val lowStockBottles: List<BottleEntity> = emptyList(),
    val todayConsumedMl: Int = 0,
    val todayPoursCount: Int = 0,
    val totalInventoryValue: Double = 0.0
)

sealed interface ScannerUiState {
    data object Idle : ScannerUiState
    data class Analyzing(val bitmap: Bitmap) : ScannerUiState
    data class Result(
        val scanResult: BottleScanResult,
        val bitmap: Bitmap,
        val photoPath: String?,
        val brandName: String,
        val productName: String,
        val category: AlcoholCategory,
        val bottleSizeMl: Int,
        val remainingPercentage: Int,
        val isOpened: Boolean,
        val purchasePrice: String,
        val minStockMl: Int,
        val notes: String,
        val isSaving: Boolean = false
    ) : ScannerUiState {
        val remainingMl: Int
            get() = ((bottleSizeMl * remainingPercentage) / 100f).roundToInt().coerceIn(0, bottleSizeMl)
        val consumedMl: Int
            get() = (bottleSizeMl - remainingMl).coerceAtLeast(0)
    }
    data class Error(val message: String) : ScannerUiState
}

class BarkeepViewModel(
    private val app: Application,
    private val repository: BarkeepRepository,
    private val settingsStore: SettingsDataStore,
    private val aiScanner: BottleAiScanner
) : ViewModel() {

    companion object {
        private const val TAG = "BarkeepViewModel"
    }

    init {
        viewModelScope.launch {
            repository.ensurePopularBrandsSeeded()
        }
    }

    val bottles: StateFlow<List<BottleEntity>> = repository.allBottles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyScanned: StateFlow<List<BottleEntity>> = repository.recentlyScannedBottles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val brands: StateFlow<List<BrandEntity>> = repository.allBrands
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val consumptionLogs: StateFlow<List<ConsumptionLogEntity>> = repository.consumptionLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stockHistory: StateFlow<List<StockHistoryEntity>> = repository.stockHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<BarSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BarSettings())

    val dashboardStats: StateFlow<DashboardStats> = combine(bottles, consumptionLogs) { bottleList, logs ->
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todayLogs = logs.filter { it.timestamp >= startOfToday }
        val totalMl = bottleList.sumOf { it.totalRemainingMl }
        val totalBottles = bottleList.sumOf { it.totalBottlesInStock }
        val openedCount = bottleList.count { it.isOpened && it.remainingMl > 0 }
        val unopenedCount = bottleList.sumOf { it.unopenedCount + if (!it.isOpened && it.remainingMl > 0) 1 else 0 }
        val brandCount = bottleList.map { it.brandName.lowercase() }.distinct().size
        val lowStock = bottleList.filter { it.isLowStock }.sortedBy { it.totalRemainingMl }
        val totalVal = bottleList.sumOf { it.estimatedValue }

        DashboardStats(
            totalBottlesInStock = totalBottles,
            openedBottlesCount = openedCount,
            unopenedBottlesCount = unopenedCount,
            totalLitres = totalMl / 1000.0,
            totalBrandsInStock = brandCount,
            lowStockBottles = lowStock,
            todayConsumedMl = todayLogs.sumOf { it.consumedMl },
            todayPoursCount = todayLogs.size,
            totalInventoryValue = totalVal
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    private val _scannerState = MutableStateFlow<ScannerUiState>(ScannerUiState.Idle)
    val scannerState: StateFlow<ScannerUiState> = _scannerState.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    fun analyzeGalleryUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val bitmap = ImageStorageHelper.loadBitmapFromUri(app, uri)
                if (bitmap == null) {
                    _scannerState.value = ScannerUiState.Error("Unable to load selected image.")
                    return@launch
                }
                analyzeBitmapInternal(bitmap)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gallery image analysis failed", e)
                _scannerState.value = ScannerUiState.Error(e.localizedMessage ?: "Image analysis failed.")
            }
        }
    }

    fun analyzeCapturedBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            analyzeBitmapInternal(bitmap)
        }
    }

    private suspend fun analyzeBitmapInternal(bitmap: Bitmap) {
        _scannerState.value = ScannerUiState.Analyzing(bitmap)
        try {
            val savedPath = ImageStorageHelper.saveBitmapToInternalStorage(app, bitmap)
            val result = aiScanner.analyzeBottleImage(bitmap, brands.value)
            val existingMatch = bottles.value.firstOrNull {
                it.brandName.equals(result.brandName, ignoreCase = true) && it.bottleSizeMl == result.bottleSizeMl
            }
            _scannerState.value = ScannerUiState.Result(
                scanResult = result,
                bitmap = bitmap,
                photoPath = savedPath,
                brandName = result.brandName,
                productName = result.productName,
                category = result.category,
                bottleSizeMl = result.bottleSizeMl,
                remainingPercentage = result.remainingPercentage,
                isOpened = result.remainingPercentage < 98,
                purchasePrice = existingMatch?.purchasePrice?.takeIf { it > 0 }?.toInt()?.toString().orEmpty(),
                minStockMl = existingMatch?.minStockMl ?: settings.value.defaultMinStockMl,
                notes = existingMatch?.notes.orEmpty()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI analysis failed", e)
            _scannerState.value = ScannerUiState.Error(e.localizedMessage ?: "Bottle analysis failed.")
        }
    }

    fun updateScanResultFields(
        brandName: String? = null,
        productName: String? = null,
        category: AlcoholCategory? = null,
        bottleSizeMl: Int? = null,
        remainingPercentage: Int? = null,
        isOpened: Boolean? = null,
        purchasePrice: String? = null,
        minStockMl: Int? = null,
        notes: String? = null
    ) {
        val current = _scannerState.value as? ScannerUiState.Result ?: return
        _scannerState.value = current.copy(
            brandName = brandName ?: current.brandName,
            productName = productName ?: current.productName,
            category = category ?: current.category,
            bottleSizeMl = bottleSizeMl ?: current.bottleSizeMl,
            remainingPercentage = (remainingPercentage ?: current.remainingPercentage).coerceIn(0, 100),
            isOpened = isOpened ?: current.isOpened,
            purchasePrice = purchasePrice ?: current.purchasePrice,
            minStockMl = minStockMl ?: current.minStockMl,
            notes = notes ?: current.notes
        )
    }

    fun saveScannedBottleToInventory(onSaved: () -> Unit) {
        val current = _scannerState.value as? ScannerUiState.Result ?: return
        if (current.brandName.isBlank()) {
            _snackbarMessage.tryEmit("Please select or enter a brand name.")
            return
        }
        viewModelScope.launch {
            _scannerState.value = current.copy(isSaving = true)
            try {
                val price = current.purchasePrice.toDoubleOrNull() ?: 0.0
                repository.saveBottleFromScan(
                    brandName = current.brandName,
                    productName = current.productName,
                    category = current.category,
                    bottleSizeMl = current.bottleSizeMl,
                    remainingMl = current.remainingMl,
                    isOpened = current.isOpened,
                    purchasePrice = price,
                    minStockMl = current.minStockMl,
                    photoPath = current.photoPath,
                    confidence = current.scanResult.confidence,
                    notes = current.notes
                )
                _scannerState.value = ScannerUiState.Idle
                _snackbarMessage.tryEmit("Saved ${current.brandName} (${current.remainingMl} ml) to inventory.")
                onSaved()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed saving scanned bottle", e)
                _scannerState.value = current.copy(isSaving = false)
                _snackbarMessage.tryEmit(e.localizedMessage ?: "Failed to save bottle.")
            }
        }
    }

    fun resetScanner() {
        _scannerState.value = ScannerUiState.Idle
    }

    fun saveManualBottle(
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
        photoUri: Uri?,
        notes: String
    ) {
        viewModelScope.launch {
            try {
                val photoPath = photoUri?.let { uri ->
                    ImageStorageHelper.loadBitmapFromUri(app, uri)?.let { bmp ->
                        ImageStorageHelper.saveBitmapToInternalStorage(app, bmp)
                    }
                }
                repository.saveBottleManually(
                    existingId = existingId,
                    brandName = brandName,
                    productName = productName,
                    category = category,
                    bottleSizeMl = bottleSizeMl,
                    remainingMl = remainingMl,
                    isOpened = isOpened,
                    unopenedCount = unopenedCount,
                    purchasePrice = purchasePrice,
                    minStockMl = minStockMl,
                    photoPath = photoPath,
                    notes = notes
                )
                _snackbarMessage.tryEmit(if (existingId == null) "Added $brandName to inventory." else "Updated $brandName.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to save bottle", e)
                _snackbarMessage.tryEmit("Could not save bottle.")
            }
        }
    }

    fun deleteBottle(bottle: BottleEntity) {
        viewModelScope.launch {
            repository.deleteBottle(bottle)
            _snackbarMessage.tryEmit("Removed ${bottle.displayTitle}.")
        }
    }

    fun recordConsumption(bottleId: Long, consumedMl: Int, notes: String) {
        viewModelScope.launch {
            val result = repository.recordConsumption(bottleId, consumedMl, notes)
            result.onSuccess {
                _snackbarMessage.tryEmit("Logged $consumedMl ml pour.")
            }.onFailure { err ->
                _snackbarMessage.tryEmit(err.message ?: "Failed to log consumption.")
            }
        }
    }

    fun recordPurchase(bottleId: Long, units: Int, unitPrice: Double, notes: String) {
        viewModelScope.launch {
            val result = repository.recordPurchase(bottleId, units, unitPrice, notes)
            result.onSuccess {
                _snackbarMessage.tryEmit("Added $units sealed bottle(s) to stock.")
            }.onFailure { err ->
                _snackbarMessage.tryEmit(err.message ?: "Failed to record purchase.")
            }
        }
    }

    fun openSealedBottle(bottleId: Long) {
        viewModelScope.launch {
            val result = repository.openSealedBottle(bottleId)
            result.onSuccess {
                _snackbarMessage.tryEmit("Opened a new sealed bottle.")
            }.onFailure { err ->
                _snackbarMessage.tryEmit(err.message ?: "Could not open bottle.")
            }
        }
    }

    fun addCustomBrand(name: String, productName: String, category: AlcoholCategory, defaultSizeMl: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCustomBrand(name, productName, category, defaultSizeMl)
            _snackbarMessage.tryEmit("Added brand \"$name\" to catalog.")
        }
    }

    fun deleteCustomBrand(brand: BrandEntity) {
        viewModelScope.launch {
            repository.deleteBrand(brand)
            _snackbarMessage.tryEmit("Deleted custom brand \"${brand.name}\".")
        }
    }

    fun observeBottleHistory(bottleId: Long) = repository.observeHistoryForBottle(bottleId)

    fun updateBarName(name: String) {
        viewModelScope.launch { settingsStore.updateBarName(name) }
    }

    fun updateCurrency(symbol: String) {
        viewModelScope.launch { settingsStore.updateCurrency(symbol) }
    }

    fun updateDefaultMinStock(ml: Int) {
        viewModelScope.launch { settingsStore.updateDefaultMinStock(ml) }
    }

    fun loadSampleInventory() {
        viewModelScope.launch {
            repository.loadSampleInventory()
            _snackbarMessage.tryEmit("Loaded sample bar inventory & logs.")
        }
    }

    fun clearInventoryData() {
        viewModelScope.launch {
            repository.clearInventoryData()
            _snackbarMessage.tryEmit("Cleared inventory & logs.")
        }
    }

    class Factory(private val app: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = BarkeepDatabase.getInstance(app)
            val repo = BarkeepRepository(db.barkeepDao())
            val settingsStore = SettingsDataStore(app)
            val scanner = PlaceholderBottleAiScanner()
            return BarkeepViewModel(app, repo, settingsStore, scanner) as T
        }
    }
}
