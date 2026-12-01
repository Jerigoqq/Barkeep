package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BottleEntity
import com.example.data.local.BrandEntity
import com.example.data.model.AlcoholCategory
import com.example.data.model.BottleSizes
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBottleSheet(
    existingBottle: BottleEntity? = null,
    brands: List<BrandEntity>,
    currencySymbol: String,
    defaultMinStockMl: Int,
    onCreateCustomBrand: (String, String, AlcoholCategory, Int) -> Unit,
    onSave: (
        existingId: Long?,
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
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var brandName by remember { mutableStateOf(existingBottle?.brandName.orEmpty()) }
    var productName by remember { mutableStateOf(existingBottle?.productName.orEmpty()) }
    var category by remember {
        mutableStateOf(existingBottle?.categoryEnum ?: AlcoholCategory.WHISKY)
    }
    var bottleSizeMl by remember { mutableIntStateOf(existingBottle?.bottleSizeMl ?: 750) }
    var isOpened by remember { mutableStateOf(existingBottle?.isOpened ?: true) }
    var remainingMl by remember {
        mutableIntStateOf(existingBottle?.remainingMl ?: bottleSizeMl)
    }
    var unopenedCount by remember { mutableIntStateOf(existingBottle?.unopenedCount ?: 0) }
    var priceText by remember {
        mutableStateOf(
            existingBottle?.purchasePrice?.takeIf { it > 0.0 }?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            }.orEmpty()
        )
    }
    var minStockText by remember {
        mutableStateOf((existingBottle?.minStockMl ?: defaultMinStockMl).toString())
    }
    var notes by remember { mutableStateOf(existingBottle?.notes.orEmpty()) }
    var pickedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showBrandPicker by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedPhotoUri = uri
    }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existingBottle == null) "Add Bottle to Inventory" else "Edit Bottle Details",
                style = MaterialTheme.typography.headlineSmall,
                color = IvoryText
            )

            // Brand Picker row
            OutlinedButton(
                onClick = { showBrandPicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pick_brand_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.LocalBar, contentDescription = null, tint = ChampagneGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (brandName.isBlank()) "Choose from 59+ Popular Brands" else "Brand: $brandName (Tap to change)",
                    color = ChampagneGold
                )
            }

            OutlinedTextField(
                value = brandName,
                onValueChange = { brandName = it },
                label = { Text("Brand Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bottle_brand_input"),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text("Product / Variant (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Text("Alcohol Category", style = MaterialTheme.typography.labelLarge, color = MutedSilver)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlcoholCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.shortName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }

            Text("Bottle Size", style = MaterialTheme.typography.labelLarge, color = MutedSilver)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BottleSizes.standardSizes.forEach { opt ->
                    FilterChip(
                        selected = bottleSizeMl == opt.sizeMl,
                        onClick = {
                            val pct = if (bottleSizeMl > 0) remainingMl.toFloat() / bottleSizeMl else 1f
                            bottleSizeMl = opt.sizeMl
                            remainingMl = if (!isOpened) opt.sizeMl else (opt.sizeMl * pct).roundToInt().coerceIn(0, opt.sizeMl)
                        },
                        label = { Text(opt.shortLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChampagneGold,
                            selectedLabelColor = ObsidianBlack
                        )
                    )
                }
            }

            // Opened vs Unopened
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianCard)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOpened) "Active Bottle: Opened" else "Active Bottle: Sealed (Full)",
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryText
                    )
                    Text(
                        text = "Adjust slider if partially consumed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
                Switch(
                    checked = isOpened,
                    onCheckedChange = { checked ->
                        isOpened = checked
                        if (!checked) remainingMl = bottleSizeMl
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = ObsidianBlack,
                        checkedTrackColor = ChampagneGold
                    )
                )
            }

            // Remaining slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianCard)
                    .padding(14.dp)
            ) {
                val pct = if (bottleSizeMl > 0) ((remainingMl.toFloat() / bottleSizeMl) * 100).roundToInt() else 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Remaining in Bottle", style = MaterialTheme.typography.labelLarge, color = MutedSilver)
                    Text(
                        text = "$remainingMl ml ($pct%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGold
                    )
                }
                Slider(
                    value = remainingMl.toFloat(),
                    onValueChange = {
                        remainingMl = it.roundToInt().coerceIn(0, bottleSizeMl)
                        if (remainingMl < bottleSizeMl) isOpened = true
                    },
                    valueRange = 0f..bottleSizeMl.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = ChampagneGold,
                        activeTrackColor = AmberGlow
                    )
                )
            }

            // Sealed backup bottles stepper
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianCard)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Unopened Sealed Backups", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                    Text("Extra full ${BottleSizes.formatSize(bottleSizeMl)} bottles", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (unopenedCount > 0) unopenedCount-- },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease sealed count", tint = IvoryText)
                    }
                    Text(
                        text = unopenedCount.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = ChampagneGold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    IconButton(
                        onClick = { unopenedCount++ },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase sealed count", tint = ChampagneGold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Price ($currencySymbol / btl)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = minStockText,
                    onValueChange = { minStockText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Min Alert (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Photo attach row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val previewModel: Any? = pickedPhotoUri ?: existingBottle?.photoPath
                if (previewModel != null) {
                    AsyncImage(
                        model = previewModel,
                        contentDescription = "Bottle photo",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = ChampagneGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (previewModel == null) "Attach Bottle Photo" else "Change Photo",
                        color = IvoryText
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Shelf Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (brandName.isNotBlank()) {
                        onSave(
                            existingBottle?.id,
                            brandName,
                            productName,
                            category,
                            bottleSizeMl,
                            remainingMl,
                            isOpened,
                            unopenedCount,
                            priceText.toDoubleOrNull() ?: 0.0,
                            minStockText.toIntOrNull() ?: defaultMinStockMl,
                            pickedPhotoUri,
                            notes
                        )
                        onDismiss()
                    }
                },
                enabled = brandName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_bottle_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBlack
                )
            ) {
                Text(
                    text = if (existingBottle == null) "Add to Bar Inventory" else "Save Changes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showBrandPicker) {
        BrandPickerDialog(
            brands = brands,
            initialCategory = category,
            onSelectBrand = { name, prod, cat, size ->
                brandName = name
                productName = prod
                category = cat
                bottleSizeMl = size
                if (!isOpened) remainingMl = size else remainingMl = remainingMl.coerceAtMost(size)
                showBrandPicker = false
            },
            onCreateCustomBrand = onCreateCustomBrand,
            onDismiss = { showBrandPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogConsumptionSheet(
    bottles: List<BottleEntity>,
    initialBottle: BottleEntity? = null,
    onConfirmConsumption: (bottleId: Long, consumedMl: Int, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val availableBottles = remember(bottles) { bottles.filter { it.totalRemainingMl > 0 } }
    var selectedBottle by remember {
        mutableStateOf(initialBottle ?: availableBottles.firstOrNull())
    }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var pourMlText by remember { mutableStateOf("60") }
    var notes by remember { mutableStateOf("") }

    val quickPours = listOf(30, 60, 90, 150, 330)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Record Bar Consumption",
                style = MaterialTheme.typography.headlineSmall,
                color = IvoryText
            )

            if (availableBottles.isEmpty()) {
                Text(
                    text = "No bottles with remaining stock. Scan or add a bottle first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver
                )
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Close")
                }
            } else {
                // Bottle selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianCard)
                            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                            .clickable { dropdownExpanded = true }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Selected Bottle", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                            Text(
                                text = selectedBottle?.let { "${it.displayTitle} (${it.totalRemainingMl} ml left)" } ?: "Select bottle",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText
                            )
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose bottle", tint = ChampagneGold)
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        availableBottles.forEach { b ->
                            DropdownMenuItem(
                                text = {
                                    Text("${b.displayTitle} • ${b.totalRemainingMl} ml left")
                                },
                                onClick = {
                                    selectedBottle = b
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Quick Pour Presets", style = MaterialTheme.typography.labelLarge, color = MutedSilver)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickPours.forEach { ml ->
                        FilterChip(
                            selected = pourMlText == ml.toString(),
                            onClick = { pourMlText = ml.toString() },
                            label = { Text("$ml ml") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = pourMlText,
                    onValueChange = { pourMlText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Consumed Quantity (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("consume_ml_input"),
                    shape = RoundedCornerShape(14.dp)
                )

                val currentBottle = selectedBottle
                val enteredMl = pourMlText.toIntOrNull() ?: 0
                if (currentBottle != null && enteredMl > 0) {
                    val afterMl = (currentBottle.totalRemainingMl - enteredMl).coerceAtLeast(0)
                    Text(
                        text = "After pour: $afterMl ml total remaining",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Note (e.g. Table 4, Cocktail, Shift Close)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Button(
                    onClick = {
                        val target = selectedBottle
                        val ml = pourMlText.toIntOrNull() ?: 0
                        if (target != null && ml > 0) {
                            onConfirmConsumption(target.id, ml, notes)
                            onDismiss()
                        }
                    },
                    enabled = selectedBottle != null && (pourMlText.toIntOrNull() ?: 0) > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_pour_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("Deduct from Inventory", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordPurchaseSheet(
    bottles: List<BottleEntity>,
    initialBottle: BottleEntity? = null,
    currencySymbol: String,
    onConfirmPurchase: (bottleId: Long, units: Int, unitPrice: Double, notes: String) -> Unit,
    onAddNewBottleInstead: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedBottle by remember { mutableStateOf(initialBottle ?: bottles.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var units by remember { mutableIntStateOf(1) }
    var unitPriceText by remember(selectedBottle) {
        mutableStateOf(
            selectedBottle?.purchasePrice?.takeIf { it > 0 }?.toInt()?.toString().orEmpty()
        )
    }
    var notes by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianElevated
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Record Stock Purchase",
                style = MaterialTheme.typography.headlineSmall,
                color = IvoryText
            )

            if (bottles.isEmpty()) {
                Text(
                    text = "Add a bottle SKU first before logging a restock purchase.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver
                )
                Button(
                    onClick = {
                        onDismiss()
                        onAddNewBottleInstead()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("Add New Bottle")
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianCard)
                            .border(1.dp, GlassBorder, RoundedCornerShape(14.dp))
                            .clickable { dropdownExpanded = true }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bottle SKU", style = MaterialTheme.typography.labelMedium, color = MutedSilver)
                            Text(
                                text = selectedBottle?.let { "${it.displayTitle} (${BottleSizes.formatSize(it.bottleSizeMl)})" } ?: "Choose bottle",
                                style = MaterialTheme.typography.titleSmall,
                                color = IvoryText
                            )
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select bottle", tint = ChampagneGold)
                    }
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        bottles.forEach { b ->
                            DropdownMenuItem(
                                text = { Text("${b.displayTitle} (${BottleSizes.formatSize(b.bottleSizeMl)})") },
                                onClick = {
                                    selectedBottle = b
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianCard)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Bottles Purchased", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (units > 1) units-- },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = IvoryText)
                        }
                        Text(
                            text = units.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = ChampagneGold,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        IconButton(
                            onClick = { units++ },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = ChampagneGold)
                        }
                    }
                }

                OutlinedTextField(
                    value = unitPriceText,
                    onValueChange = { unitPriceText = it },
                    label = { Text("Unit Purchase Price ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Supplier / Invoice Note (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )

                Button(
                    onClick = {
                        val b = selectedBottle ?: return@Button
                        onConfirmPurchase(b.id, units, unitPriceText.toDoubleOrNull() ?: b.purchasePrice, notes)
                        onDismiss()
                    },
                    enabled = selectedBottle != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("confirm_purchase_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ChampagneGold,
                        contentColor = ObsidianBlack
                    )
                ) {
                    Text("Add $units Sealed Bottle(s)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
