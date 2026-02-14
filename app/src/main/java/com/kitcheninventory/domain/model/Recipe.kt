package com.kitcheninventory.domain.model

data class Recipe(
    val id: Long = 0,
    val name: String,
    val description: String,
    val instructions: String,
    val ingredients: List<RecipeIngredient>,
    val servings: Int,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val calories: Int = 0,
    val dietTags: List<DietType> = emptyList(),
    val cuisineType: String = "",
    val imageUri: String? = null,
    val isFavorite: Boolean = false
) {
    val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes

    fun matchPercentage(availableItems: List<InventoryItem>): Int {
        if (ingredients.isEmpty()) return 0
        val availableNames = availableItems.map { it.name.lowercase() }.toSet()
        val matchedCount = ingredients.count { ingredient ->
            availableNames.any { available ->
                available.contains(ingredient.name.lowercase()) ||
                    ingredient.name.lowercase().contains(available)
            }
        }
        return (matchedCount * 100) / ingredients.size
    }

    fun missingIngredients(availableItems: List<InventoryItem>): List<RecipeIngredient> {
        val availableNames = availableItems.map { it.name.lowercase() }.toSet()
        return ingredients.filter { ingredient ->
            availableNames.none { available ->
                available.contains(ingredient.name.lowercase()) ||
                    ingredient.name.lowercase().contains(available)
            }
        }
    }
}

data class RecipeIngredient(
    val name: String,
    val quantity: Double,
    val unit: String
)
