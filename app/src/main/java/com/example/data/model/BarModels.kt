package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class AlcoholCategory(
    val displayName: String,
    val shortName: String,
    val liquidColor: Color,
    val liquidDeepColor: Color,
    val accentColor: Color
) {
    WHISKY(
        displayName = "Whisky",
        shortName = "Whisky",
        liquidColor = Color(0xFFE08E26),
        liquidDeepColor = Color(0xFF7A3B06),
        accentColor = Color(0xFFF5B041)
    ),
    VODKA(
        displayName = "Vodka",
        shortName = "Vodka",
        liquidColor = Color(0xFFB3E5FC),
        liquidDeepColor = Color(0xFF5D99C6),
        accentColor = Color(0xFF81D4FA)
    ),
    RUM(
        displayName = "Rum",
        shortName = "Rum",
        liquidColor = Color(0xFFC86D25),
        liquidDeepColor = Color(0xFF5D2708),
        accentColor = Color(0xFFE59866)
    ),
    GIN(
        displayName = "Gin",
        shortName = "Gin",
        liquidColor = Color(0xFFA7FFEB),
        liquidDeepColor = Color(0xFF39796B),
        accentColor = Color(0xFF64FFDA)
    ),
    TEQUILA(
        displayName = "Tequila",
        shortName = "Tequila",
        liquidColor = Color(0xFFF4D03F),
        liquidDeepColor = Color(0xFF9A7D0A),
        accentColor = Color(0xFFF7DC6F)
    ),
    WINE_SPARKLING(
        displayName = "Wine & Sparkling",
        shortName = "Wine",
        liquidColor = Color(0xFFC0392B),
        liquidDeepColor = Color(0xFF5B1218),
        accentColor = Color(0xFFE74C3C)
    ),
    BEER(
        displayName = "Beer",
        shortName = "Beer",
        liquidColor = Color(0xFFF5B041),
        liquidDeepColor = Color(0xFFA05B00),
        accentColor = Color(0xFFF8C471)
    ),
    OTHER(
        displayName = "Other Spirits",
        shortName = "Other",
        liquidColor = Color(0xFFD4AF37),
        liquidDeepColor = Color(0xFF6E570E),
        accentColor = Color(0xFFE5C158)
    );

    companion object {
        fun fromString(value: String?): AlcoholCategory {
            if (value.isNullOrBlank()) return OTHER
            return entries.firstOrNull {
                it.name.equals(value, ignoreCase = true) ||
                    it.displayName.equals(value, ignoreCase = true) ||
                    it.shortName.equals(value, ignoreCase = true)
            } ?: OTHER
        }
    }
}

data class BottleSizeOption(
    val sizeMl: Int,
    val label: String,
    val shortLabel: String
)

object BottleSizes {
    val standardSizes = listOf(
        BottleSizeOption(180, "180 ml (Nip)", "180 ml"),
        BottleSizeOption(375, "375 ml (Half)", "375 ml"),
        BottleSizeOption(500, "500 ml", "500 ml"),
        BottleSizeOption(700, "700 ml", "700 ml"),
        BottleSizeOption(750, "750 ml (Standard)", "750 ml"),
        BottleSizeOption(1000, "1 Litre (1000 ml)", "1 L"),
        BottleSizeOption(1750, "1.75 Litres (Handle)", "1.75 L")
    )

    fun formatSize(ml: Int): String = when (ml) {
        1000 -> "1 L"
        1750 -> "1.75 L"
        else -> "$ml ml"
    }
}

enum class ConfidenceLevel(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    companion object {
        fun fromString(value: String?): ConfidenceLevel {
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
        }
    }
}

enum class StockEventType(val label: String) {
    SCAN("AI Scan"),
    PURCHASE("Stock Purchase"),
    CONSUMPTION("Pour / Consumed"),
    ADJUSTMENT("Manual Adjustment"),
    CREATED("Added Manually"),
    OPENED_NEW("Opened Sealed Bottle")
}

enum class ReportPeriod(val label: String, val days: Int) {
    DAILY("Daily", 1),
    WEEKLY("Weekly", 7),
    MONTHLY("Monthly", 30)
}
