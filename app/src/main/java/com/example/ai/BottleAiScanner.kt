package com.example.ai

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.local.BrandEntity
import com.example.data.model.AlcoholCategory
import com.example.data.model.ConfidenceLevel
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

data class BottleScanResult(
    val brandName: String,
    val productName: String,
    val category: AlcoholCategory,
    val bottleSizeMl: Int,
    val estimatedRemainingMl: Int,
    val remainingPercentage: Int,
    val estimatedConsumedMl: Int,
    val confidence: ConfidenceLevel,
    val analysisNote: String,
    val isSampleEstimate: Boolean
)

/**
 * Interface for AI bottle recognition and liquid level estimation.
 * Routed through a single repository contract so Firebase AI Logic (Gemini Vision)
 * can be plugged in seamlessly when Firebase is enabled.
 */
interface BottleAiScanner {
    suspend fun analyzeBottleImage(
        bitmap: Bitmap,
        knownBrands: List<BrandEntity>
    ): BottleScanResult
}

/**
 * Placeholder sample implementation used when Firebase AI Logic is not enabled.
 * Analyzes basic image color/brightness distribution to return a clearly labeled
 * sample bottle estimate, while letting the user manually adjust every field.
 */
class PlaceholderBottleAiScanner : BottleAiScanner {
    override suspend fun analyzeBottleImage(
        bitmap: Bitmap,
        knownBrands: List<BrandEntity>
    ): BottleScanResult {
        delay(850L)

        val width = bitmap.width.coerceAtLeast(1)
        val height = bitmap.height.coerceAtLeast(1)
        val centerX = width / 2

        var amberScore = 0f
        var clearScore = 0f
        var darkPixels = 0
        var totalSamples = 0

        // Sample vertical strip down the center of the image to approximate liquid vs empty upper glass
        val upperRows = (height * 0.25f).toInt()..(height * 0.45f).toInt()
        val lowerRows = (height * 0.55f).toInt()..(height * 0.80f).toInt()

        var lowerBrightnessSum = 0f
        var upperBrightnessSum = 0f
        var lowerCount = 0
        var upperCount = 0

        val xOffsets = listOf(-width / 10, 0, width / 10)
        for (y in (height * 0.2f).toInt() until (height * 0.85f).toInt() step maxOf(1, height / 30)) {
            for (dx in xOffsets) {
                val px = (centerX + dx).coerceIn(0, width - 1)
                val pixel = bitmap.getPixel(px, y)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                val brightness = (0.299f * r + 0.587f * g + 0.114f * b) / 255f

                if (r > g + 15 && g > b + 10) {
                    amberScore += 1f
                } else if (abs(r - b) < 25 && brightness > 0.45f) {
                    clearScore += 1f
                }
                if (brightness < 0.22f) darkPixels++
                totalSamples++

                if (y in upperRows) {
                    upperBrightnessSum += brightness
                    upperCount++
                } else if (y in lowerRows) {
                    lowerBrightnessSum += brightness
                    lowerCount++
                }
            }
        }

        val upperAvg = if (upperCount > 0) upperBrightnessSum / upperCount else 0.5f
        val lowerAvg = if (lowerCount > 0) lowerBrightnessSum / lowerCount else 0.4f
        val brightnessDrop = (upperAvg - lowerAvg).coerceIn(-0.4f, 0.4f)

        val rawPercent = ((0.60f + brightnessDrop * 0.55f) * 100f)
            .roundToInt()
            .coerceIn(18, 92)

        val detectedCategory = when {
            amberScore > clearScore * 1.15f -> AlcoholCategory.WHISKY
            clearScore > amberScore -> AlcoholCategory.VODKA
            else -> AlcoholCategory.WHISKY
        }

        val preferredBrandName = when (detectedCategory) {
            AlcoholCategory.WHISKY -> "Johnnie Walker Black Label"
            AlcoholCategory.VODKA -> "Grey Goose"
            AlcoholCategory.GIN -> "Bombay Sapphire"
            else -> "Johnnie Walker Black Label"
        }

        val matchedBrand = knownBrands.firstOrNull {
            it.name.equals(preferredBrandName, ignoreCase = true)
        } ?: knownBrands.firstOrNull {
            it.category == detectedCategory.name
        }

        val brandName = matchedBrand?.name ?: preferredBrandName
        val sizeMl = matchedBrand?.defaultSizeMl ?: 750
        val remainingMl = ((sizeMl * rawPercent) / 100f).roundToInt()
        val consumedMl = (sizeMl - remainingMl).coerceAtLeast(0)

        val darkRatio = if (totalSamples > 0) darkPixels.toFloat() / totalSamples else 0.3f
        val confidence = when {
            darkRatio > 0.65f -> ConfidenceLevel.LOW
            abs(brightnessDrop) > 0.12f -> ConfidenceLevel.MEDIUM
            else -> ConfidenceLevel.MEDIUM
        }

        return BottleScanResult(
            brandName = brandName,
            productName = matchedBrand?.productName.orEmpty(),
            category = detectedCategory,
            bottleSizeMl = sizeMl,
            estimatedRemainingMl = remainingMl,
            remainingPercentage = rawPercent,
            estimatedConsumedMl = consumedMl,
            confidence = confidence,
            analysisNote = "Sample estimate based on image tone; verify brand and adjust liquid slider.",
            isSampleEstimate = true
        )
    }
}
