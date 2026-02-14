package com.kitcheninventory.domain.model

import java.time.LocalDate

data class MealPlan(
    val id: Long = 0,
    val date: LocalDate,
    val mealType: MealType,
    val recipeId: Long,
    val recipeName: String,
    val servings: Int = 1,
    val isCompleted: Boolean = false,
    val notes: String = ""
)

enum class MealType(val displayName: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack")
}

data class WeeklyMealPlan(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val meals: Map<LocalDate, List<MealPlan>>
) {
    val totalMeals: Int get() = meals.values.sumOf { it.size }
    val completedMeals: Int get() = meals.values.sumOf { dayMeals -> dayMeals.count { it.isCompleted } }
}
