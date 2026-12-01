package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.BarSettings
import com.example.data.local.BrandEntity
import com.example.data.model.AlcoholCategory
import com.example.data.model.BottleSizes
import com.example.ui.components.BrandPickerDialog
import com.example.ui.components.CategoryPill
import com.example.ui.components.ConfidenceBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.VisualBottleView
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianCard
import com.example.ui.viewmodel.ScannerUiState
import kotlin.math.roundToInt

@Composable
fun ScannerScreen(
    scannerState: ScannerUiState,
    brands: List<BrandEntity>,
    settings: BarSettings,
    onGalleryImagePicked: (android.net.Uri) -> Unit,
    onBitmapCaptured: (Bitmap) -> Unit,
    onUpdateResultFields: (
        brandName: String?,
        productName: String?,
        category: AlcoholCategory?,
        bottleSizeMl: Int?,
        remainingPercentage: Int?,
        isOpened: Boolean?,
        purchasePrice: String?,
        minStockMl: Int?,
        notes: String?
    ) -> Unit,
    onCreateCustomBrand: (String, String, AlcoholCategory, Int) -> Unit,
    onSaveToInventory: () -> Unit,
    onResetScanner: () -> Unit
) {
    val context = LocalContext.current
    var cameraActive by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedNotice by remember { mutableStateOf(false) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            cameraActive = true
            permissionDeniedNotice = false
        } else {
            permissionDeniedNotice = true
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            cameraActive = false
            onGalleryImagePicked(uri)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        when (scannerState) {
            is ScannerUiState.Idle -> {
                if (cameraActive && hasCameraPermission) {
                    LiveBottleCameraView(
                        onCaptured = { bmp ->
                            cameraActive = false
                            onBitmapCaptured(bmp)
                        },
                        onOpenGallery = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onCloseCamera = { cameraActive = false }
                    )
                } else {
                    ScannerIdleContent(
                        permissionDeniedNotice = permissionDeniedNotice,
                        onLaunchCamera = {
                            if (hasCameraPermission) {
                                cameraActive = true
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        onLaunchGallery = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }

            is ScannerUiState.Analyzing -> {
                ScannerAnalyzingContent(bitmap = scannerState.bitmap)
            }

            is ScannerUiState.Result -> {
                ScannerResultContent(
                    state = scannerState,
                    brands = brands,
                    currencySymbol = settings.currencySymbol,
                    onUpdateResultFields = onUpdateResultFields,
                    onCreateCustomBrand = onCreateCustomBrand,
                    onSaveToInventory = onSaveToInventory,
                    onResetScanner = onResetScanner
                )
            }

            is ScannerUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlassCard(highlightGold = false) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = CrimsonAlert,
                                modifier = Modifier.size(36.dp)
                            )
                            Text("Scan Failed", style = MaterialTheme.typography.titleLarge, color = IvoryText)
                            Text(
                                text = scannerState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                            Button(
                                onClick = onResetScanner,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ChampagneGold,
                                    contentColor = ObsidianBlack
                                )
                            ) {
                                Text("Try Again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScannerIdleContent(
    permissionDeniedNotice: Boolean,
    onLaunchCamera: () -> Unit,
    onLaunchGallery: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "AI Bottle Scanner",
            style = MaterialTheme.typography.headlineMedium,
            color = IvoryText
        )
        Text(
            text = "Capture or upload a bottle photo to estimate brand, size, remaining ml, and consumed volume.",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSilver
        )

        // Hero Guide Card
        GlassCard(highlightGold = true) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_bottle_guide),
                    contentDescription = stringResource(R.string.cd_scanner_guide),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.86f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Liquid Level & Brand Estimation",
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Place bottle upright against a clean backdrop with front label visible.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }
        }

        if (permissionDeniedNotice) {
            GlassCard {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = AmberWarning)
                    Text(
                        text = "Camera permission was denied. You can still upload any bottle photo from your gallery below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }
        }

        Button(
            onClick = onLaunchCamera,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("scanner_open_camera_btn"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ChampagneGold,
                contentColor = ObsidianBlack
            )
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Take Bottle Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onLaunchGallery,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("scanner_upload_gallery_btn"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = ChampagneGold)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Upload from Gallery", style = MaterialTheme.typography.titleMedium, color = IvoryText)
        }

        // Disclaimer
        GlassCard {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = AmberWarning,
                    modifier = Modifier.size(18.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Accuracy Notice",
                        style = MaterialTheme.typography.labelLarge,
                        color = IvoryText
                    )
                    Text(
                        text = stringResource(R.string.scanner_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveBottleCameraView(
    onCaptured: (Bitmap) -> Unit,
    onOpenGallery: () -> Unit,
    onCloseCamera: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember { ContextCompat.getMainExecutor(context) }

    val previewView = remember { PreviewView(context) }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torchOn by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Log.e("ScannerCamera", "Camera bind failed", e)
                cameraError = e.localizedMessage ?: "Camera unavailable on this device."
            }
        }
        cameraProviderFuture.addListener(listener, mainExecutor)
        onDispose {
            try {
                cameraProviderFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (cameraError != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = cameraError ?: "Camera unavailable",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IvoryText
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onOpenGallery) {
                    Text("Choose Photo from Gallery")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(onClick = onCloseCamera) {
                    Text("Back")
                }
            }
        } else {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            // Bottle alignment reticle overlay
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 210.dp, height = 360.dp)
                    .border(
                        width = 2.dp,
                        color = ChampagneGold.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Text(
                    text = "Align upright bottle inside frame",
                    style = MaterialTheme.typography.labelMedium,
                    color = ChampagneGold,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp)
                        .background(ObsidianBlack.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Top bar controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onCloseCamera,
                    shape = RoundedCornerShape(999.dp),
                    color = ObsidianBlack.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        color = IvoryText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                IconButton(
                    onClick = {
                        torchOn = !torchOn
                        camera?.cameraControl?.enableTorch(torchOn)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBlack.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = if (torchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                        contentDescription = "Toggle flash",
                        tint = ChampagneGold
                    )
                }
            }

            // Bottom capture bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.9f))
                        )
                    )
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenGallery,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(ObsidianCard)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = "Pick from gallery", tint = IvoryText)
                }

                // Shutter button
                Surface(
                    onClick = {
                        if (!isCapturing) {
                            isCapturing = true
                            imageCapture.takePicture(
                                mainExecutor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = imageProxyToBitmap(image)
                                        image.close()
                                        isCapturing = false
                                        if (bmp != null) onCaptured(bmp)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        Log.e("ScannerCamera", "Capture failed", exception)
                                        isCapturing = false
                                    }
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .size(74.dp)
                        .testTag("camera_shutter_button"),
                    shape = CircleShape,
                    color = ChampagneGold
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCapturing) {
                            CircularProgressIndicator(
                                color = ObsidianBlack,
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp
                            )
                        } else {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = "Capture bottle",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.size(52.dp))
            }
        }
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    return try {
        val raw = image.toBitmap()
        val rotation = image.imageInfo.rotationDegrees.toFloat()
        if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
        } else {
            raw
        }
    } catch (e: Exception) {
        Log.e("ScannerCamera", "Bitmap conversion failed", e)
        null
    }
}

@Composable
private fun ScannerAnalyzingContent(bitmap: Bitmap) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard(highlightGold = true) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_bottle_preview),
                        modifier = Modifier
                            .size(width = 96.dp, height = 148.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, ChampagneGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    VisualBottleView(
                        fillFraction = 0.65f,
                        category = AlcoholCategory.WHISKY,
                        width = 88.dp,
                        height = 160.dp,
                        isScanning = true
                    )
                }
                CircularProgressIndicator(color = ChampagneGold)
                Text(
                    text = "Analyzing Bottle & Liquid Level...",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
                Text(
                    text = "Detecting brand label, bottle capacity, and remaining pour percentage.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
            }
        }
    }
}

@Composable
private fun ScannerResultContent(
    state: ScannerUiState.Result,
    brands: List<BrandEntity>,
    currencySymbol: String,
    onUpdateResultFields: (
        brandName: String?,
        productName: String?,
        category: AlcoholCategory?,
        bottleSizeMl: Int?,
        remainingPercentage: Int?,
        isOpened: Boolean?,
        purchasePrice: String?,
        minStockMl: Int?,
        notes: String?
    ) -> Unit,
    onCreateCustomBrand: (String, String, AlcoholCategory, Int) -> Unit,
    onSaveToInventory: () -> Unit,
    onResetScanner: () -> Unit
) {
    var showBrandPicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Confidence
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Scan Result",
                style = MaterialTheme.typography.headlineMedium,
                color = IvoryText
            )
            ConfidenceBadge(confidence = state.scanResult.confidence)
        }

        // Required notice when Firebase AI Logic is not enabled
        if (state.scanResult.isSampleEstimate) {
            GlassCard {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(R.string.scanner_sample_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold
                    )
                }
            }
        }

        // Visual Bottle + Metrics Breakdown Card
        GlassCard(highlightGold = true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    VisualBottleView(
                        fillFraction = state.remainingPercentage / 100f,
                        category = state.category,
                        width = 92.dp,
                        height = 185.dp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${state.remainingPercentage}% remaining",
                        style = MaterialTheme.typography.labelLarge,
                        color = ChampagneGold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryPill(category = state.category)
                        Image(
                            bitmap = state.bitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_bottle_preview),
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, GlassBorder, RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Text(
                        text = if (state.productName.isNotBlank()) "${state.brandName} ${state.productName}" else state.brandName,
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText
                    )

                    MetricLine("Bottle Size", BottleSizes.formatSize(state.bottleSizeMl))
                    MetricLine("Estimated Remaining", "${state.remainingMl} ml", highlight = true)
                    MetricLine("Remaining %", "${state.remainingPercentage}%")
                    MetricLine("Estimated Consumed", "${state.consumedMl} ml")

                    OutlinedButton(
                        onClick = { showBrandPicker = true },
                        modifier = Modifier.height(38.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = ChampagneGold, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Brand", color = ChampagneGold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Manual Correction Slider
        GlassCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Manual Level Adjustment",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        text = "${state.remainingMl} ml (${state.remainingPercentage}%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = AmberGlow
                    )
                }

                Slider(
                    value = state.remainingPercentage.toFloat(),
                    onValueChange = { pct ->
                        val rounded = pct.roundToInt().coerceIn(0, 100)
                        onUpdateResultFields(
                            null, null, null, null,
                            rounded,
                            rounded < 98,
                            null, null, null
                        )
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier.testTag("scanner_manual_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = ChampagneGold,
                        activeTrackColor = AmberGlow
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(25, 50, 75, 100).forEach { pct ->
                        FilterChip(
                            selected = state.remainingPercentage == pct,
                            onClick = {
                                onUpdateResultFields(
                                    null, null, null, null,
                                    pct, pct < 98, null, null, null
                                )
                            },
                            label = { Text("$pct%") },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }
            }
        }

        // Bottle Size & Details Adjustment
        GlassCard {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Bottle Capacity & Details", style = MaterialTheme.typography.titleMedium, color = IvoryText)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BottleSizes.standardSizes.forEach { opt ->
                        FilterChip(
                            selected = state.bottleSizeMl == opt.sizeMl,
                            onClick = {
                                onUpdateResultFields(null, null, null, opt.sizeMl, null, null, null, null, null)
                            },
                            label = { Text(opt.shortLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AlcoholCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = state.category == cat,
                            onClick = {
                                onUpdateResultFields(null, null, cat, null, null, null, null, null, null)
                            },
                            label = { Text(cat.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChampagneGold,
                                selectedLabelColor = ObsidianBlack
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.isOpened) "Bottle Status: Opened" else "Bottle Status: Unopened",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                    Switch(
                        checked = state.isOpened,
                        onCheckedChange = {
                            onUpdateResultFields(null, null, null, null, null, it, null, null, null)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBlack,
                            checkedTrackColor = ChampagneGold
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = state.purchasePrice,
                        onValueChange = { onUpdateResultFields(null, null, null, null, null, null, it, null, null) },
                        label = { Text("Price ($currencySymbol)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = state.minStockMl.toString(),
                        onValueChange = { v ->
                            val parsed = v.filter { it.isDigit() }.toIntOrNull() ?: 0
                            onUpdateResultFields(null, null, null, null, null, null, null, parsed, null)
                        },
                        label = { Text("Min Alert (ml)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }
        }

        // Approximate disclaimer
        Text(
            text = stringResource(R.string.scanner_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MutedSilver,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onResetScanner,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("scanner_retake_btn"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = IvoryText)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rescan", color = IvoryText)
            }
            Button(
                onClick = onSaveToInventory,
                enabled = !state.isSaving,
                modifier = Modifier
                    .weight(1.6f)
                    .height(52.dp)
                    .testTag("scanner_save_inventory_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ChampagneGold,
                    contentColor = ObsidianBlack
                )
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(color = ObsidianBlack, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save to Inventory", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showBrandPicker) {
        BrandPickerDialog(
            brands = brands,
            initialCategory = state.category,
            onSelectBrand = { name, product, cat, size ->
                onUpdateResultFields(name, product, cat, size, null, null, null, null, null)
                showBrandPicker = false
            },
            onCreateCustomBrand = onCreateCustomBrand,
            onDismiss = { showBrandPicker = false }
        )
    }
}

@Composable
private fun MetricLine(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (highlight) ChampagneGold else IvoryText
        )
    }
}
