package com.example

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.BottleEntity
import com.example.ui.components.AddEditBottleSheet
import com.example.ui.components.LogConsumptionSheet
import com.example.ui.components.RecordPurchaseSheet
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BarkeepTheme
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.viewmodel.BarkeepViewModel

enum class BarkeepTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME(R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    SCANNER(R.string.nav_scanner, Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt, "nav_scanner"),
    INVENTORY(R.string.nav_inventory, Icons.Filled.Inventory2, Icons.Outlined.Inventory2, "nav_inventory"),
    REPORTS(R.string.nav_reports, Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_reports"),
    SETTINGS(R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            BarkeepTheme {
                BarkeepAppRoot()
            }
        }
    }
}

@Composable
fun BarkeepAppRoot() {
    val context = LocalContext.current
    val viewModel: BarkeepViewModel = viewModel(
        factory = BarkeepViewModel.Factory(context.applicationContext as Application)
    )

    val bottles by viewModel.bottles.collectAsStateWithLifecycle()
    val recentlyScanned by viewModel.recentlyScanned.collectAsStateWithLifecycle()
    val brands by viewModel.brands.collectAsStateWithLifecycle()
    val consumptionLogs by viewModel.consumptionLogs.collectAsStateWithLifecycle()
    val stockHistory by viewModel.stockHistory.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(BarkeepTab.HOME) }
    var selectedBottleDetail by remember { mutableStateOf<BottleEntity?>(null) }

    var showAddEditSheet by remember { mutableStateOf(false) }
    var bottleToEdit by remember { mutableStateOf<BottleEntity?>(null) }

    var showConsumptionSheet by remember { mutableStateOf(false) }
    var bottleForConsumption by remember { mutableStateOf<BottleEntity?>(null) }

    var showPurchaseSheet by remember { mutableStateOf(false) }
    var bottleForPurchase by remember { mutableStateOf<BottleEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = currentTab != BarkeepTab.HOME) {
        currentTab = BarkeepTab.HOME
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavRail = maxWidth >= 600.dp
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ObsidianCard,
                        contentColor = IvoryText,
                        actionColor = ChampagneGold
                    )
                }
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = ObsidianElevated,
                        tonalElevation = 0.dp
                    ) {
                        BarkeepTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        containerColor = ObsidianElevated,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        BarkeepTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ObsidianBlack,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 960.dp)
                    ) {
                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(durationMillis = 200),
                            label = "tab_crossfade"
                        ) { tab ->
                            when (tab) {
                                BarkeepTab.HOME -> DashboardScreen(
                                    stats = stats,
                                    recentlyScanned = recentlyScanned,
                                    settings = settings,
                                    isExpandedWidth = isExpanded,
                                    onNavigateToScanner = { currentTab = BarkeepTab.SCANNER },
                                    onNavigateToInventory = { currentTab = BarkeepTab.INVENTORY },
                                    onOpenLogPour = {
                                        bottleForConsumption = null
                                        showConsumptionSheet = true
                                    },
                                    onOpenPurchase = { bottle ->
                                        bottleForPurchase = bottle
                                        showPurchaseSheet = true
                                    },
                                    onOpenAddManual = {
                                        bottleToEdit = null
                                        showAddEditSheet = true
                                    },
                                    onBottleClick = { bottle ->
                                        selectedBottleDetail = bottle
                                        currentTab = BarkeepTab.INVENTORY
                                    },
                                    onLoadSampleData = { viewModel.loadSampleInventory() }
                                )

                                BarkeepTab.SCANNER -> ScannerScreen(
                                    scannerState = scannerState,
                                    brands = brands,
                                    settings = settings,
                                    onGalleryImagePicked = viewModel::analyzeGalleryUri,
                                    onBitmapCaptured = viewModel::analyzeCapturedBitmap,
                                    onUpdateResultFields = viewModel::updateScanResultFields,
                                    onCreateCustomBrand = viewModel::addCustomBrand,
                                    onSaveToInventory = {
                                        viewModel.saveScannedBottleToInventory {
                                            currentTab = BarkeepTab.INVENTORY
                                        }
                                    },
                                    onResetScanner = viewModel::resetScanner
                                )

                                BarkeepTab.INVENTORY -> InventoryScreen(
                                    bottles = bottles,
                                    settings = settings,
                                    selectedBottleForDetail = selectedBottleDetail,
                                    observeBottleHistory = viewModel::observeBottleHistory,
                                    onSelectBottleDetail = { selectedBottleDetail = it },
                                    onAddManualBottle = {
                                        bottleToEdit = null
                                        showAddEditSheet = true
                                    },
                                    onEditBottle = { bottle ->
                                        bottleToEdit = bottle
                                        showAddEditSheet = true
                                    },
                                    onDeleteBottle = viewModel::deleteBottle,
                                    onLogPour = { bottle ->
                                        bottleForConsumption = bottle
                                        showConsumptionSheet = true
                                    },
                                    onRecordPurchase = { bottle ->
                                        bottleForPurchase = bottle
                                        showPurchaseSheet = true
                                    },
                                    onOpenSealedBottle = viewModel::openSealedBottle,
                                    onLaunchScanner = { currentTab = BarkeepTab.SCANNER }
                                )

                                BarkeepTab.REPORTS -> ReportsScreen(
                                    bottles = bottles,
                                    consumptionLogs = consumptionLogs,
                                    stockHistory = stockHistory,
                                    settings = settings,
                                    onOpenLogPour = {
                                        bottleForConsumption = null
                                        showConsumptionSheet = true
                                    }
                                )

                                BarkeepTab.SETTINGS -> SettingsScreen(
                                    settings = settings,
                                    brands = brands,
                                    onUpdateBarName = viewModel::updateBarName,
                                    onUpdateCurrency = viewModel::updateCurrency,
                                    onUpdateDefaultMinStock = viewModel::updateDefaultMinStock,
                                    onAddCustomBrand = viewModel::addCustomBrand,
                                    onLoadSampleInventory = viewModel::loadSampleInventory,
                                    onClearInventoryData = viewModel::clearInventoryData
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddEditSheet) {
        AddEditBottleSheet(
            existingBottle = bottleToEdit,
            brands = brands,
            currencySymbol = settings.currencySymbol,
            defaultMinStockMl = settings.defaultMinStockMl,
            onCreateCustomBrand = viewModel::addCustomBrand,
            onSave = viewModel::saveManualBottle,
            onDismiss = { showAddEditSheet = false }
        )
    }

    if (showConsumptionSheet) {
        LogConsumptionSheet(
            bottles = bottles,
            initialBottle = bottleForConsumption,
            onConfirmConsumption = viewModel::recordConsumption,
            onDismiss = { showConsumptionSheet = false }
        )
    }

    if (showPurchaseSheet) {
        RecordPurchaseSheet(
            bottles = bottles,
            initialBottle = bottleForPurchase,
            currencySymbol = settings.currencySymbol,
            onConfirmPurchase = viewModel::recordPurchase,
            onAddNewBottleInstead = {
                bottleToEdit = null
                showAddEditSheet = true
            },
            onDismiss = { showPurchaseSheet = false }
        )
    }
}
