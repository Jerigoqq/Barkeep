package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.local.BarSettings
import com.example.data.local.BottleEntity
import com.example.data.local.StockHistoryEntity
import com.example.data.model.AlcoholCategory
import com.example.data.model.BottleSizes
import com.example.data.model.ConfidenceLevel
import com.example.data.model.StockEventType
import com.example.ui.components.BarFormatters
import com.example.ui.components.CategoryPill
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniBottleGauge
import com.example.ui.components.VisualBottleView
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import kotlinx.coroutines.flow.Flow

private enum class StockFilter(val label: String) {
    ALL("All"),
    OPENED("Opened"),
    UNOPENED("Sealed"),
    LOW_STOCK("Low Stock")
}

@Composable
fun InventoryScreen(
    bottles: List<BottleEntity>,
    settings: BarSettings,
    selectedBottleForDetail: BottleEntity?,
    observeBottleHistory: (Long) -> Flow<List<StockHistoryEntity>>,
    onSelectBottleDetail: (BottleEntity?) -> Unit,
    onAddManualBottle: () -> Unit,
    onEditBottle: (BottleEntity) -> Unit,
    onDeleteBottle: (BottleEntity) -> Unit,
    onLogPour: (BottleEntity) -> Unit,
    onRecordPurchase: (BottleEntity) -> Unit,
    onOpenSealedBottle: (Long) -> Unit,
    onLaunchScanner: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AlcoholCategory?>(null) }
    var stockFilter by remember { mutableStateOf(StockFilter.ALL) }

    val filteredBottles = remember(bottles, searchQuery, selectedCategory, stockFilter) {
        bottles.filter { b ->
            val qMatch = searchQuery.isBlank() ||
                b.brandName.contains(searchQuery, ignoreCase = true) ||
                b.productName.contains(searchQuery, ignoreCase = true) ||
                b.notes.contains(searchQuery, ignoreCase = true)
            val catMatch = selectedCategory == null || b.category == selectedCategory?.name
            val statusMatch = when (stockFilter) {
                StockFilter.ALL -> true
                StockFilter.OPENED -> b.isOpened
                StockFilter.UNOPENED -> !b.isOpened || b.unopenedCount > 0
                StockFilter.LOW_STOCK -> b.isLowStock
            }
            qMatch && catMatch && statusMatch
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header & Search
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Bar Inventory", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                        Text(
                            text = "${bottles.size} SKU(s) • ${bottles.sumOf { it.totalBottlesInStock }} total bottles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                    OutlinedButton(
                        onClick = onLaunchScanner,
                        modifier = Modifier.height(42.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("AI Scan", color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search brand, variant, or shelf...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inventory_search_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                // Status Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StockFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = stockFilter == filter,
                            onClick = { stockFilter = filter },
                            label = { Text(filter.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                // Category Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Spirits") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AmberGlow,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                    AlcoholCategory.entries.filter { it != AlcoholCategory.OTHER }.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                            },
                            label = { Text(cat.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberGlow,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
            }

            if (filteredBottles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = ChampagneGold.copy(alpha = 0.65f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (bottles.isEmpty()) "No bottles in inventory yet" else "No matching bottles found",
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Text(
                            text = "Tap + to add manually or use AI Scan to log your first bottle.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredBottles, key = { it.id }) { bottle ->
                        InventoryBottleCard(
                            bottle = bottle,
                            currencySymbol = settings.currencySymbol,
                            onClick = { onSelectBottleDetail(bottle) },
                            onQuickPour = { onLogPour(bottle) },
                            onQuickPurchase = { onRecordPurchase(bottle) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onAddManualBottle,
            containerColor = ChampagneGold,
            contentColor = ObsidianBlack,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("inventory_add_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add bottle")
        }
    }

    if (selectedBottleForDetail != null) {
        val currentLiveBottle = bottles.firstOrNull { it.id == selectedBottleForDetail.id } ?: selectedBottleForDetail
        val history by observeBottleHistory(currentLiveBottle.id).collectAsStateWithLifecycle(initialValue = emptyList())
        BottleDetailSheet(
            bottle = currentLiveBottle,
            history = history,
            currencySymbol = settings.currencySymbol,
            onDismiss = { onSelectBottleDetail(null) },
            onEdit = {
                onSelectBottleDetail(null)
                onEditBottle(currentLiveBottle)
            },
            onLogPour = {
                onSelectBottleDetail(null)
                onLogPour(currentLiveBottle)
            },
            onRecordPurchase = {
                onSelectBottleDetail(null)
                onRecordPurchase(currentLiveBottle)
            },
            onOpenSealed = { onOpenSealedBottle(currentLiveBottle.id) },
            onDelete = {
                onSelectBottleDetail(null)
                onDeleteBottle(currentLiveBottle)
            }
        )
    }
}

@Composable
private fun InventoryBottleCard(
    bottle: BottleEntity,
    currencySymbol: String,
    onClick: () -> Unit,
    onQuickPour: () -> Unit,
    onQuickPurchase: () -> Unit
) {
    GlassCard(
        highlightGold = bottle.isLowStock,
        onClick = onClick,
        modifier = Modifier.testTag("inventory_card_${bottle.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (bottle.photoPath != null) {
                    AsyncImage(
                        model = bottle.photoPath,
                        contentDescription = bottle.displayTitle,
                        modifier = Modifier
                            .size(width = 50.dp, height = 68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    MiniBottleGauge(
                        fillFraction = bottle.remainingPercentage / 100f,
                        category = bottle.categoryEnum
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = bottle.displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (bottle.isLowStock) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CrimsonAlert.copy(alpha = 0.18f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(12.dp))
                                    Text("Low", style = MaterialTheme.typography.labelSmall, color = CrimsonAlert)
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryPill(category = bottle.categoryEnum)
                        Text(
                            text = BottleSizes.formatSize(bottle.bottleSizeMl),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSilver
                        )
                        Text(
                            text = if (bottle.isOpened) "• Opened" else "• Sealed",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (bottle.isOpened) AmberGlow else EmeraldSuccess
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${bottle.remainingMl} ml (${bottle.remainingPercentage}%)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ChampagneGold
                        )
                        if (bottle.unopenedCount > 0) {
                            Text(
                                text = "+${bottle.unopenedCount} sealed",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldSuccess
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (bottle.remainingPercentage / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = if (bottle.isLowStock) CrimsonAlert else bottle.categoryEnum.accentColor,
                        trackColor = ObsidianCard
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (bottle.purchasePrice > 0) {
                        "Value: ${BarFormatters.formatCurrency(bottle.estimatedValue, currencySymbol)}"
                    } else {
                        "Total: ${bottle.totalRemainingMl} ml"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onQuickPour,
                        enabled = bottle.totalRemainingMl > 0,
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Default.LocalBar, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pour", style = MaterialTheme.typography.labelMedium, color = IvoryText)
                    }
                    OutlinedButton(
                        onClick = onQuickPurchase,
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restock", style = MaterialTheme.typography.labelMedium, color = IvoryText)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottleDetailSheet(
    bottle: BottleEntity,
    history: List<StockHistoryEntity>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onLogPour: () -> Unit,
    onRecordPurchase: () -> Unit,
    onOpenSealed: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(bottle.displayTitle, style = MaterialTheme.typography.headlineSmall, color = IvoryText)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryPill(category = bottle.categoryEnum)
                        Text(BottleSizes.formatSize(bottle.bottleSizeMl), style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                    }
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit bottle", tint = ChampagneGold)
                    }
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete bottle", tint = CrimsonAlert)
                    }
                }
            }

            // Visual bottle + summary
            GlassCard(highlightGold = true) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    VisualBottleView(
                        fillFraction = bottle.remainingPercentage / 100f,
                        category = bottle.categoryEnum,
                        width = 80.dp,
                        height = 158.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${bottle.remainingMl} ml remaining (${bottle.remainingPercentage}%)",
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold
                        )
                        Text(
                            text = "Consumed from active bottle: ${bottle.consumedMl} ml",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                        Text(
                            text = "Sealed backup bottles: ${bottle.unopenedCount}",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText
                        )
                        Text(
                            text = "Total stock: ${bottle.totalRemainingMl} ml (min ${bottle.minStockMl} ml)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (bottle.isLowStock) CrimsonAlert else EmeraldSuccess
                        )
                        if (bottle.purchasePrice > 0.0) {
                            Text(
                                text = "Est. Value: ${BarFormatters.formatCurrency(bottle.estimatedValue, currencySymbol)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = IvoryText
                            )
                        }
                        bottle.lastScanConfidence?.let {
                            ConfidenceBadge(confidence = ConfidenceLevel.fromString(it))
                        }
                    }
                }
            }

            if (bottle.photoPath != null) {
                AsyncImage(
                    model = bottle.photoPath,
                    contentDescription = bottle.displayTitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onLogPour,
                    enabled = bottle.totalRemainingMl > 0,
                    modifier = Modifier.weight(1f).height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Icon(Icons.Default.LocalBar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Pour", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onRecordPurchase,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Purchase", color = IvoryText)
                }
            }

            if (bottle.unopenedCount > 0 && bottle.remainingMl < bottle.bottleSizeMl) {
                OutlinedButton(
                    onClick = onOpenSealed,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, tint = AmberGlow)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Next Sealed Bottle (${bottle.unopenedCount} left)", color = AmberGlow)
                }
            }

            // Stock History timeline
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Stock History", style = MaterialTheme.typography.titleMedium, color = IvoryText)
            }

            if (history.isEmpty()) {
                Text("No history events yet.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
            } else {
                history.take(15).forEach { entry ->
                    val eventLabel = StockEventType.entries.firstOrNull { it.name == entry.eventType }?.label ?: entry.eventType
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianCard)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(eventLabel, style = MaterialTheme.typography.labelLarge, color = IvoryText)
                            Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                            Text(
                                BarFormatters.formatDateTime(entry.timestamp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSilver
                            )
                        }
                        if (entry.deltaMl != 0) {
                            val sign = if (entry.deltaMl > 0) "+" else ""
                            Text(
                                text = "$sign${entry.deltaMl} ml",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (entry.deltaMl > 0) EmeraldSuccess else AmberGlow
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = ObsidianElevated,
            title = { Text("Delete Bottle?", color = IvoryText) },
            text = {
                Text(
                    "Remove ${bottle.displayTitle} from your inventory? Past consumption logs will remain in analytics.",
                    color = MutedSilver
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = IvoryText)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = MutedSilver)
                }
            }
        )
    }
}
