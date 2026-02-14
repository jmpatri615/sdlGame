package com.kitcheninventory.service

import com.kitcheninventory.domain.model.*
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealPlanGenerator @Inject constructor(
    private val recipeSuggestionEngine: RecipeSuggestionEngine
) {
    fun generateWeeklyPlan(
        recipes: List<Recipe>,
        inventory: List<InventoryItem>,
        dietPreferences: List<DietPreference>,
        startDate: LocalDate,
        mealsPerDay: List<MealType> = listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER)
    ): List<MealPlan> {
        val suggestions = recipeSuggestionEngine.suggestRecipes(recipes, inventory, dietPreferences)
        if (suggestions.isEmpty()) return emptyList()

        val mealPlans = mutableListOf<MealPlan>()
        val usedRecipeIds = mutableSetOf<Long>()

        for (dayOffset in 0..6) {
            val date = startDate.plusDays(dayOffset.toLong())

            for (mealType in mealsPerDay) {
                val suitableRecipes = suggestions
                    .filter { it.recipe.id !in usedRecipeIds || usedRecipeIds.size >= suggestions.size }
                    .filter { suggestion -> isSuitableForMeal(suggestion.recipe, mealType) }

                val selected = suitableRecipes.firstOrNull()
                    ?: suggestions.firstOrNull { it.recipe.id !in usedRecipeIds }
                    ?: suggestions.firstOrNull()

                selected?.let {
                    mealPlans.add(
                        MealPlan(
                            date = date,
                            mealType = mealType,
                            recipeId = it.recipe.id,
                            recipeName = it.recipe.name,
                            servings = it.recipe.servings
                        )
                    )
                    usedRecipeIds.add(it.recipe.id)
                }
            }
        }

        return mealPlans
    }

    private fun isSuitableForMeal(recipe: Recipe, mealType: MealType): Boolean {
        val name = recipe.name.lowercase()
        val cuisine = recipe.cuisineType.lowercase()

        return when (mealType) {
            MealType.BREAKFAST -> {
                name.contains("breakfast") || name.contains("egg") ||
                    name.contains("oat") || name.contains("pancake") ||
                    name.contains("smoothie") || name.contains("toast") ||
                    name.contains("cereal") || name.contains("muffin") ||
                    recipe.totalTimeMinutes <= 15
            }
            MealType.LUNCH -> {
                name.contains("salad") || name.contains("sandwich") ||
                    name.contains("wrap") || name.contains("soup") ||
                    name.contains("bowl") || recipe.totalTimeMinutes <= 30
            }
            MealType.DINNER -> {
                name.contains("stir-fry") || name.contains("pasta") ||
                    name.contains("chicken") || name.contains("salmon") ||
                    name.contains("steak") || name.contains("curry") ||
                    name.contains("roast") || recipe.totalTimeMinutes > 15
            }
            MealType.SNACK -> {
                name.contains("snack") || name.contains("smoothie") ||
                    name.contains("bar") || name.contains("dip") ||
                    recipe.totalTimeMinutes <= 10
            }
        }
    }

    fun getShoppingList(
        mealPlans: List<MealPlan>,
        recipes: List<Recipe>,
        inventory: List<InventoryItem>
    ): List<RecipeIngredient> {
        val allNeededIngredients = mutableMapOf<String, RecipeIngredient>()

        for (plan in mealPlans) {
            val recipe = recipes.find { it.id == plan.recipeId } ?: continue
            for (ingredient in recipe.ingredients) {
                val key = ingredient.name.lowercase()
                val existing = allNeededIngredients[key]
                if (existing != null) {
                    allNeededIngredients[key] = existing.copy(
                        quantity = existing.quantity + (ingredient.quantity * plan.servings)
                    )
                } else {
                    allNeededIngredients[key] = ingredient.copy(
                        quantity = ingredient.quantity * plan.servings
                    )
                }
            }
        }

        // Remove items we already have
        val inventoryNames = inventory.map { it.name.lowercase() }.toSet()
        return allNeededIngredients.values.filter { ingredient ->
            inventoryNames.none { it.contains(ingredient.name.lowercase()) ||
                ingredient.name.lowercase().contains(it) }
        }
    }
}
