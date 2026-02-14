package com.kitcheninventory.data.repository

import com.kitcheninventory.data.local.dao.FoodWasteDao
import com.kitcheninventory.data.local.database.toDomain
import com.kitcheninventory.data.local.database.toEntity
import com.kitcheninventory.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FoodWasteRepository @Inject constructor(
    private val foodWasteDao: FoodWasteDao
) {
    fun getAllWaste(): Flow<List<FoodWaste>> =
        foodWasteDao.getAllWaste().map { items -> items.map { it.toDomain() } }

    fun getWasteForDateRange(startDate: LocalDate, endDate: LocalDate): Flow<List<FoodWaste>> =
        foodWasteDao.getWasteForDateRange(startDate.toString(), endDate.toString())
            .map { items -> items.map { it.toDomain() } }

    suspend fun addWaste(waste: FoodWaste): Long =
        foodWasteDao.insertWaste(waste.toEntity())

    suspend fun deleteWaste(waste: FoodWaste) =
        foodWasteDao.deleteWaste(waste.toEntity())

    fun getTotalWasteCost(): Flow<Double> =
        foodWasteDao.getTotalWasteCost().map { it ?: 0.0 }

    fun getWasteStats(): Flow<WasteStats> {
        val thirtyDaysAgo = LocalDate.now().minusDays(30)
        return combine(
            foodWasteDao.getAllWaste(),
            foodWasteDao.getWasteCountByCategory(),
            foodWasteDao.getWasteCountByReason(),
            foodWasteDao.getTotalWasteCost()
        ) { allWaste, categoryCount, reasonCount, totalCost ->
            val wasteByCategory = categoryCount.associate { wcc ->
                (FoodCategory.entries.find { it.displayName == wcc.category } ?: FoodCategory.OTHER) to wcc.count
            }
            val wasteByReason = reasonCount.associate { wrc ->
                (WasteReason.entries.find { it.displayName == wrc.reason } ?: WasteReason.OTHER) to wrc.count
            }

            val weeklyData = allWaste
                .map { it.toDomain() }
                .filter { it.dateWasted.isAfter(thirtyDaysAgo) }
                .groupBy { it.dateWasted.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)) }
                .map { (weekStart, items) -> weekStart to items.size }
                .sortedBy { it.first }

            val recommendations = generateRecommendations(wasteByCategory, wasteByReason, allWaste.size)

            WasteStats(
                totalItemsWasted = allWaste.size,
                totalEstimatedCost = totalCost ?: 0.0,
                mostWastedCategory = wasteByCategory.maxByOrNull { it.value }?.key,
                mostCommonReason = wasteByReason.maxByOrNull { it.value }?.key,
                wasteByCategory = wasteByCategory,
                wasteByReason = wasteByReason,
                weeklyTrend = weeklyData,
                recommendations = recommendations
            )
        }
    }

    private fun generateRecommendations(
        wasteByCategory: Map<FoodCategory, Int>,
        wasteByReason: Map<WasteReason, Int>,
        totalItems: Int
    ): List<String> {
        val recommendations = mutableListOf<String>()

        if (totalItems == 0) {
            recommendations.add("Start tracking your food waste to get personalized recommendations.")
            return recommendations
        }

        // Category-based recommendations
        wasteByCategory.maxByOrNull { it.value }?.let { (category, count) ->
            when (category) {
                FoodCategory.PRODUCE -> {
                    recommendations.add("You waste the most produce. Try buying smaller quantities or freezing extras.")
                    recommendations.add("Consider meal prepping with fresh produce early in the week.")
                }
                FoodCategory.DAIRY -> {
                    recommendations.add("Dairy products are your top waste. Check expiration dates when shopping.")
                    recommendations.add("Use dairy in recipes before their expiration date approaches.")
                }
                FoodCategory.MEAT -> {
                    recommendations.add("Meat waste is costly. Freeze portions you won't use within 2 days.")
                    recommendations.add("Plan meat-based meals earlier in the week after shopping.")
                }
                FoodCategory.GRAINS -> {
                    recommendations.add("Store bread and grains in airtight containers or freeze extras.")
                }
                else -> {
                    recommendations.add("${category.displayName} is your most wasted category. Consider buying less or finding new recipes.")
                }
            }
        }

        // Reason-based recommendations
        wasteByReason.maxByOrNull { it.value }?.let { (reason, _) ->
            when (reason) {
                WasteReason.EXPIRED -> {
                    recommendations.add("Many items expire unused. Try the 'first in, first out' method.")
                    recommendations.add("Set reminders for items approaching expiration.")
                }
                WasteReason.SPOILED -> {
                    recommendations.add("Check your fridge temperature (should be below 40F/4C).")
                    recommendations.add("Store produce properly - some items shouldn't be refrigerated.")
                }
                WasteReason.LEFTOVER -> {
                    recommendations.add("Reduce portion sizes or plan leftover meals for the next day.")
                    recommendations.add("Get creative with leftovers - stir-fries, soups, and wraps work great.")
                }
                WasteReason.OVERPORTIONED -> {
                    recommendations.add("Try cooking smaller portions. You can always make more if needed.")
                }
                else -> {
                    recommendations.add("Track your waste reasons to identify patterns and reduce waste.")
                }
            }
        }

        // General recommendations based on volume
        if (totalItems > 20) {
            recommendations.add("Your waste is high. Try making a shopping list based on your meal plan.")
        }

        return recommendations.take(5)
    }
}
