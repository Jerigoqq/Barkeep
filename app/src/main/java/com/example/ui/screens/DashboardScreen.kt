package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.BarSettings
import com.example.data.local.BottleEntity
import com.example.data.model.BottleSizes
import com.example.data.model.ConfidenceLevel
import com.example.ui.components.BarFormatters
import com.example.ui.components.CategoryPill
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.MiniBottleGauge
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.viewmodel.DashboardStats

@Composable
fun DashboardScreen(
    stats: DashboardStats,
    recentlyScanned: List<BottleEntity>,
    settings: BarSettings,
    isExpandedWidth: Boolean,
    onNavigateToScanner: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onOpenLogPour: () -> Unit,
    onOpenPurchase: (BottleEntity?) -> Unit,
    onOpenAddManual: () -> Unit,
    onBottleClick: (BottleEntity) -> Unit,
    onLoadSampleData: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        ChampagneGold.copy(alpha = 0.35f),
                        RoundedCornerShape(24.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_bar_hero),
                    contentDescription = stringResource(R.string.cd_bar_hero),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBlack.copy(alpha = 0.35f),
                                    ObsidianBlack.copy(alpha = 0.88f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ObsidianBlack.copy(alpha = 0.72f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = ChampagneGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "BARKEEP AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                        Text(
                            text = "${stats.totalBottlesInStock} bottles • ${BarFormatters.formatLitres(stats.totalLitres)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = settings.barName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Live Cellar & Back-Bar Overview",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = onNavigateToScanner,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("dashboard_scan_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBlack
                            )
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Action Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    icon = Icons.Default.LocalBar,
                    label = "Log Pour",
                    onClick = onOpenLogPour,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_log_pour_btn")
                )
                QuickActionButton(
                    icon = Icons.Default.AddShoppingCart,
                    label = "Purchase",
                    onClick = { onOpenPurchase(null) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_purchase_btn")
                )
                QuickActionButton(
                    icon = Icons.Default.Add,
                    label = "Add Bottle",
                    onClick = onOpenAddManual,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_add_bottle_btn")
                )
            }
        }

        // Empty State Helper if no bottles yet
        if (stats.totalBottlesInStock == 0) {
            item {
                GlassCard(highlightGold = true) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Start Your Bar Inventory",
                            style = MaterialTheme.typography.titleLarge,
                            color = ChampagneGold
                        )
                        Text(
                            text = "Scan bottles with your camera to estimate remaining liquid, add bottles manually, or load a sample bar setup to explore analytics.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToScanner,
                                modifier = Modifier.weight(1f).height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianBlack
                                )
                            ) {
                                Text("Scan Bottle", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onLoadSampleData,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("load_sample_data_btn")
                            ) {
                                Text("Load Sample Bar", color = IvoryText)
                            }
                        }
                    }
                }
            }
        }

        // KPI Grid
        item {
            val columns = if (isExpandedWidth) 3 else 2
            val kpis = listOf(
                KpiItem(
                    title = "Bottles in Stock",
                    value = "${stats.totalBottlesInStock}",
                    subtitle = "${stats.openedBottlesCount} opened • ${stats.unopenedBottlesCount} sealed",
                    icon = Icons.Default.Inventory2,
                    accent = ChampagneGold
                ),
                KpiItem(
                    title = "Total Alcohol",
                    value = BarFormatters.formatLitres(stats.totalLitres),
                    subtitle = "Estimated liquid volume",
                    icon = Icons.Default.Opacity,
                    accent = AmberGlow
                ),
                KpiItem(
                    title = "Active Brands",
                    value = "${stats.totalBrandsInStock}",
                    subtitle = "Across bar shelves",
                    icon = Icons.Default.WineBar,
                    accent = ChampagneGold
                ),
                KpiItem(
                    title = "Inventory Value",
                    value = BarFormatters.formatCurrency(stats.totalInventoryValue, settings.currencySymbol),
                    subtitle = "Based on purchase price",
                    icon = Icons.Default.Payments,
                    accent = EmeraldSuccess
                ),
                KpiItem(
                    title = "Today's Consumption",
                    value = "${stats.todayConsumedMl} ml",
                    subtitle = "${stats.todayPoursCount} pour(s) logged today",
                    icon = Icons.Default.TrendingDown,
                    accent = AmberGlow
                ),
                KpiItem(
                    title = "Low-Stock Alerts",
                    value = "${stats.lowStockBottles.size}",
                    subtitle = if (stats.lowStockBottles.isEmpty()) "All levels healthy" else "Needs restock",
                    icon = Icons.Default.WarningAmber,
                    accent = if (stats.lowStockBottles.isEmpty()) EmeraldSuccess else CrimsonAlert
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                kpis.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            KpiCard(item = item, modifier = Modifier.weight(1f))
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Recently Scanned Bottles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recently Scanned Bottles",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText
                    )
                    FilledTonalButton(
                        onClick = onNavigateToScanner,
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("New Scan", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (recentlyScanned.isEmpty()) {
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("No bottles scanned yet", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                Text(
                                    "Use the AI Scanner tab to capture or upload a bottle photo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentlyScanned, key = { it.id }) { bottle ->
                            GlassCard(
                                modifier = Modifier.width(220.dp),
                                onClick = { onBottleClick(bottle) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (bottle.photoPath != null) {
                                        AsyncImage(
                                            model = bottle.photoPath,
                                            contentDescription = bottle.displayTitle,
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(12.dp)),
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
                                        Text(
                                            text = bottle.displayTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = IvoryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${bottle.remainingMl} / ${bottle.bottleSizeMl} ml (${bottle.remainingPercentage}%)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ChampagneGold
                                        )
                                        bottle.lastScanConfidence?.let {
                                            ConfidenceBadge(confidence = ConfidenceLevel.fromString(it))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Low-Stock Alerts
        if (stats.lowStockBottles.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = CrimsonAlert,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Low-Stock Alerts",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText
                            )
                        }
                        FilledTonalButton(
                            onClick = onNavigateToInventory,
                            modifier = Modifier.height(36.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text("View All", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    stats.lowStockBottles.take(5).forEach { bottle ->
                        GlassCard(
                            onClick = { onBottleClick(bottle) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MiniBottleGauge(
                                    fillFraction = bottle.remainingPercentage / 100f,
                                    category = bottle.categoryEnum
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = bottle.displayTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        CategoryPill(category = bottle.categoryEnum)
                                        Text(
                                            text = "${bottle.totalRemainingMl} ml left (min ${bottle.minStockMl} ml)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrimsonAlert
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onOpenPurchase(bottle) },
                                    modifier = Modifier.height(40.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Text("Restock", color = ChampagneGold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class KpiItem(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun KpiCard(item: KpiItem, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = item.accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = item.value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
