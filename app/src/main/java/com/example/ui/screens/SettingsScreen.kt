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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BarSettings
import com.example.data.local.BrandEntity
import com.example.data.model.AlcoholCategory
import com.example.ui.components.BrandPickerDialog
import com.example.ui.components.GlassCard
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated

@Composable
fun SettingsScreen(
    settings: BarSettings,
    brands: List<BrandEntity>,
    onUpdateBarName: (String) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onUpdateDefaultMinStock: (Int) -> Unit,
    onAddCustomBrand: (String, String, AlcoholCategory, Int) -> Unit,
    onLoadSampleInventory: () -> Unit,
    onClearInventoryData: () -> Unit
) {
    var barNameDraft by remember(settings.barName) { mutableStateOf(settings.barName) }
    var minStockDraft by remember(settings.defaultMinStockMl) {
        mutableStateOf(settings.defaultMinStockMl.toString())
    }
    var showBrandDirectory by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val currencies = listOf("₹", "$", "€", "£")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Settings", style = MaterialTheme.typography.headlineMedium, color = IvoryText)
                Text("Venue profile, brand catalog & scanner preferences", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
            }
        }

        // Venue Profile
        item {
            GlassCard(highlightGold = true) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storefront, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Venue Profile & Defaults", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }

                    OutlinedTextField(
                        value = barNameDraft,
                        onValueChange = { barNameDraft = it },
                        label = { Text("Bar / Venue Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { onUpdateBarName(barNameDraft) },
                            modifier = Modifier.height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ChampagneGold,
                                contentColor = ObsidianBlack
                            )
                        ) {
                            Text("Save Name", fontWeight = FontWeight.Bold)
                        }
                    }

                    Text("Currency Symbol", style = MaterialTheme.typography.labelLarge, color = MutedSilver)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currencies.forEach { sym ->
                            FilterChip(
                                selected = settings.currencySymbol == sym,
                                onClick = { onUpdateCurrency(sym) },
                                label = { Text(sym, style = MaterialTheme.typography.titleMedium) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChampagneGold,
                                    selectedLabelColor = ObsidianBlack
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = minStockDraft,
                            onValueChange = { minStockDraft = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Default Low-Stock Alert (ml)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        OutlinedButton(
                            onClick = {
                                minStockDraft.toIntOrNull()?.let { onUpdateDefaultMinStock(it) }
                            },
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Apply", color = ChampagneGold)
                        }
                    }
                }
            }
        }

        // Brand Catalog
        item {
            GlassCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalBar, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Alcohol Brand Database", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    Text(
                        text = "${brands.size} total brands loaded across Whisky, Vodka, Rum, Gin, Tequila, Wine & Sparkling, and Beer (${brands.count { it.isCustom }} custom).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                    Button(
                        onClick = { showBrandDirectory = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_brand_directory_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = ObsidianBlack
                        )
                    ) {
                        Text("Browse & Add Custom Brands", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // AI Vision Status Card
        item {
            GlassCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Bottle Scanner Mode", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    Text(
                        text = "Currently running in on-device sample estimation mode because Firebase AI Logic is not enabled. All scan results include manual slider and brand correction before saving.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
            }
        }

        // Data Management
        item {
            GlassCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Dataset, contentDescription = null, tint = ChampagneGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Inventory Data Tools", style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    }
                    OutlinedButton(
                        onClick = onLoadSampleInventory,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Load Sample Bar Inventory", color = IvoryText)
                    }
                    OutlinedButton(
                        onClick = { showClearConfirm = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null, tint = CrimsonAlert)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear All Inventory & Logs", color = CrimsonAlert)
                    }
                }
            }
        }
    }

    if (showBrandDirectory) {
        BrandPickerDialog(
            brands = brands,
            onSelectBrand = { _, _, _, _ -> showBrandDirectory = false },
            onCreateCustomBrand = onAddCustomBrand,
            onDismiss = { showBrandDirectory = false }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = ObsidianElevated,
            title = { Text("Clear Inventory Data?", color = IvoryText) },
            text = {
                Text("This removes all bottles, consumption logs, and stock history from local storage. Your brand database remains intact.", color = MutedSilver)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        onClearInventoryData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = IvoryText)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel", color = MutedSilver)
                }
            }
        )
    }
}
