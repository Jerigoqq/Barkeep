package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BarSettings
import com.example.data.local.BottleEntity
import com.example.data.local.ConsumptionLogEntity
import com.example.data.local.StockHistoryEntity
import com.example.data.model.AlcoholCategory
import com.example.data.model.ReportPeriod
import com.example.data.model.StockEventType
import com.example.ui.components.BarChartPoint
import com.example.ui.components.BarFormatters
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.CategoryPill
import com.example.ui.components.CategorySlice
import com.example.ui.components.ConsumptionBarChart
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    bottles: List<BottleEntity>,
    consumptionLogs: List<ConsumptionLogEntity>,
    stockHistory: List<StockHistoryEntity>,
    settings: BarSettings,
    onOpenLogPour: () -> Unit
) {
    var selectedPeriod by remember { mutableStateOf(ReportPeriod.WEEKLY) }
    var historyTab by remember { mutableIntStateOf(0) } // 0 = Consumption, 1 = Purchases

    val now = remember { System.currentTimeMillis() }
    val periodStartMs = remember(selectedPeriod, now) {
        Calendar.getInstance().apply {
            timeInMillis = now
            add(Calendar.DAY_OF_YEAR, -(selectedPeriod.days - 1))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val filteredLogs = remember(consumptionLogs, periodStartMs) {
        consumptionLogs.filter { it.timestamp >= periodStartMs }
    }

    val periodTotalMl = remember(filteredLogs) { filteredLogs.sumOf { it.consumedMl } }

    val chartPoints = remember(filteredLogs, selectedPeriod) {
        buildChartPoints(filteredLogs, selectedPeriod)
    }

    val topBrands = remember(filteredLogs) {
        filteredLogs
            .groupBy { it.brandName }
            .mapValues { (_, list) -> list.sumOf { it.consumedMl } }
            .entries
            .sortedByDescending { it.value }
            .take(5)
    }

    val categorySlices = remember(bottles) {
        bottles
            .groupBy { it.categoryEnum }
            .map { (cat, list) -> CategorySlice(cat, list.sumOf { it.totalRemainingMl }) }
            .filter { it.totalMl > 0 }
            .sortedByDescending { it.totalMl }
    }

    val totalLitres = remember(bottles) { bottles.sumOf { it.totalRemainingMl } / 1000.0 }
    val totalInventoryValue = remember(bottles) { bottles.sumOf { it.estimatedValue } }
    val lowStockBottles = remember(bottles) { bottles.filter { it.isLowStock } }
    val purchaseHistory = remember(stockHistory) {
        stockHistory.filter {
            it.eventType == StockEventType.PURCHASE.name || it.eventType == StockEventType.CREATED.name
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Reports & Analytics", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                    Text("Consumption trends & stock valuation", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
                Button(
                    onClick = onOpenLogPour,
                    modifier = Modifier.height(44.dp).testTag("reports_log_pour_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Icon(Icons.Default.LocalBar, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Pour", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Period Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportPeriod.entries.forEach { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { selectedPeriod = period },
                        label = { Text(period.label) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }
        }

        // Consumption Chart Card
        item {
            GlassCard(highlightGold = true) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${selectedPeriod.label} Consumption",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            Text(
                                text = "${filteredLogs.size} pour event(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                        Text(
                            text = "$periodTotalMl ml",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold
                        )
                    }
                    ConsumptionBarChart(points = chartPoints)
                }
            }
        }

        // Current Stock by Category Donut
        item {
            GlassCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Current Stock by Category",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    CategoryDonutChart(slices = categorySlices, totalLitres = totalLitres)
                }
            }
        }

        // Estimated Inventory Value + Most Consumed Brands
        item {
            GlassCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Payments, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Estimated Inventory Value", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                            Text("${bottles.sumOf { it.totalBottlesInStock }} total bottles in cellar", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        }
                    }
                    Text(
                        text = BarFormatters.formatCurrency(totalInventoryValue, settings.currencySymbol),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldSuccess
                    )
                }
            }
        }

        // Most Consumed Brands
        item {
            GlassCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Most Consumed Brands (${selectedPeriod.label})",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    if (topBrands.isEmpty()) {
                        Text(
                            text = "No consumption logged for this period yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    } else {
                        val maxBrandMl = topBrands.maxOf { it.value }.coerceAtLeast(1)
                        topBrands.forEachIndexed { idx, entry ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${entry.key}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryText
                                    )
                                    Text(
                                        text = "${entry.value} ml",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = ChampagneGold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { entry.value.toFloat() / maxBrandMl.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = AmberGlow,
                                    trackColor = ObsidianCard
                                )
                            }
                        }
                    }
                }
            }
        }

        // Low Stock Products
        if (lowStockBottles.isNotEmpty()) {
            item {
                GlassCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Low-Stock Products", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        }
                        lowStockBottles.forEach { b ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(b.displayTitle, style = MaterialTheme.typography.bodyMedium, color = IvoryText, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${b.totalRemainingMl} / ${b.minStockMl} ml", style = MaterialTheme.typography.labelMedium, color = CrimsonAlert)
                            }
                        }
                    }
                }
            }
        }

        // Consumption History vs Stock Purchase History Tabs
        item {
            TabRow(
                selectedTabIndex = historyTab,
                containerColor = ObsidianCard,
                contentColor = ChampagneGold,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = historyTab == 0,
                    onClick = { historyTab = 0 },
                    text = { Text("Consumption History") }
                )
                Tab(
                    selected = historyTab == 1,
                    onClick = { historyTab = 1 },
                    text = { Text("Purchase History") }
                )
            }
        }

        if (historyTab == 0) {
            if (consumptionLogs.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = "No consumption pours recorded yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(consumptionLogs.take(30), key = { "c_${it.id}" }) { log ->
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(log.brandName, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CategoryPill(category = AlcoholCategory.fromString(log.category))
                                    Text(
                                        BarFormatters.formatDateTime(log.timestamp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSilver
                                    )
                                }
                                if (log.notes.isNotBlank()) {
                                    Text(log.notes, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                }
                            }
                            Text(
                                text = "-${log.consumedMl} ml",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AmberGlow
                            )
                        }
                    }
                }
            }
        } else {
            if (purchaseHistory.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = "No stock purchase records yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(purchaseHistory.take(30), key = { "p_${it.id}" }) { item ->
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(20.dp))
                                Column {
                                    Text(item.brandName, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                    Text(item.notes, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                    Text(
                                        BarFormatters.formatDateTime(item.timestamp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSilver
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${item.deltaMl} ml",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldSuccess
                                )
                                if (item.purchaseAmount > 0) {
                                    Text(
                                        text = BarFormatters.formatCurrency(item.purchaseAmount, settings.currencySymbol),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildChartPoints(
    logs: List<ConsumptionLogEntity>,
    period: ReportPeriod
): List<BarChartPoint> {
    val now = System.currentTimeMillis()
    val cal = Calendar.getInstance()
    return when (period) {
        ReportPeriod.DAILY -> {
            // 6 4-hour buckets for today
            val buckets = (0..5).map { b ->
                val startH = b * 4
                val endH = startH + 4
                val sum = logs.filter { log ->
                    cal.timeInMillis = log.timestamp
                    val h = cal.get(Calendar.HOUR_OF_DAY)
                    h in startH until endH
                }.sumOf { it.consumedMl }
                BarChartPoint("${startH}h", sum)
            }
            buckets
        }
        ReportPeriod.WEEKLY -> {
            val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
            (6 downTo 0).map { offset ->
                val dayCal = Calendar.getInstance().apply {
                    timeInMillis = now
                    add(Calendar.DAY_OF_YEAR, -offset)
                }
                val targetDay = dayCal.get(Calendar.DAY_OF_YEAR)
                val targetYear = dayCal.get(Calendar.YEAR)
                val sum = logs.filter { log ->
                    cal.timeInMillis = log.timestamp
                    cal.get(Calendar.DAY_OF_YEAR) == targetDay && cal.get(Calendar.YEAR) == targetYear
                }.sumOf { it.consumedMl }
                BarChartPoint(dayFormat.format(Date(dayCal.timeInMillis)), sum)
            }
        }
        ReportPeriod.MONTHLY -> {
            // 4 weekly buckets over last 28-30 days
            (3 downTo 0).map { weekBack ->
                val end = now - weekBack * 7L * 86_400_000L
                val start = end - 7L * 86_400_000L
                val sum = logs.filter { it.timestamp in start..end }.sumOf { it.consumedMl }
                BarChartPoint("W${4 - weekBack}", sum)
            }
        }
    }
}
