package com.kitcheninventory.domain.model

import java.time.LocalDate

data class FoodWaste(
    val id: Long = 0,
    val itemName: String,
    val category: FoodCategory,
    val quantity: Double,
    val unit: MeasureUnit,
    val reason: WasteReason,
    val dateWasted: LocalDate = LocalDate.now(),
    val estimatedCost: Double = 0.0,
    val imageUri: String? = null
)

enum class WasteReason(val displayName: String) {
    EXPIRED("Expired"),
    SPOILED("Spoiled"),
    LEFTOVER("Leftover"),
    OVERCOOKED("Overcooked / Burned"),
    OVERPORTIONED("Over-portioned"),
    DIDNT_LIKE("Didn't Like"),
    OTHER("Other")
}

data class WasteStats(
    val totalItemsWasted: Int,
    val totalEstimatedCost: Double,
    val mostWastedCategory: FoodCategory?,
    val mostCommonReason: WasteReason?,
    val wasteByCategory: Map<FoodCategory, Int>,
    val wasteByReason: Map<WasteReason, Int>,
    val weeklyTrend: List<Pair<LocalDate, Int>>,
    val recommendations: List<String>
)
