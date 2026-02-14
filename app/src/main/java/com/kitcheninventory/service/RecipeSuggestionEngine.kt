package com.kitcheninventory.service

import com.kitcheninventory.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeSuggestionEngine @Inject constructor() {

    fun suggestRecipes(
        recipes: List<Recipe>,
        inventory: List<InventoryItem>,
        dietPreferences: List<DietPreference> = emptyList()
    ): List<RecipeSuggestion> {
        val activeDiets = dietPreferences.filter { it.isActive }.map { it.dietType }
        val allergies = dietPreferences.flatMap { it.allergies }.map { it.lowercase() }.toSet()

        return recipes
            .filter { recipe -> filterByDiet(recipe, activeDiets) }
            .filter { recipe -> filterByAllergies(recipe, allergies) }
            .map { recipe ->
                val matchPercent = recipe.matchPercentage(inventory)
                val missing = recipe.missingIngredients(inventory)
                RecipeSuggestion(
                    recipe = recipe,
                    matchPercentage = matchPercent,
                    missingIngredients = missing,
                    canMake = missing.isEmpty(),
                    priority = calculatePriority(recipe, inventory, matchPercent)
                )
            }
            .sortedByDescending { it.priority }
    }

    fun suggestUsingExpiringItems(
        recipes: List<Recipe>,
        inventory: List<InventoryItem>
    ): List<RecipeSuggestion> {
        val expiringItems = inventory.filter { it.isExpiringSoon || it.isExpired }
        if (expiringItems.isEmpty()) return emptyList()

        val expiringNames = expiringItems.map { it.name.lowercase() }.toSet()

        return recipes
            .filter { recipe ->
                recipe.ingredients.any { ingredient ->
                    expiringNames.any { expiring ->
                        ingredient.name.lowercase().contains(expiring) ||
                            expiring.contains(ingredient.name.lowercase())
                    }
                }
            }
            .map { recipe ->
                val matchPercent = recipe.matchPercentage(inventory)
                val missing = recipe.missingIngredients(inventory)
                RecipeSuggestion(
                    recipe = recipe,
                    matchPercentage = matchPercent,
                    missingIngredients = missing,
                    canMake = missing.isEmpty(),
                    priority = matchPercent + 20, // Boost priority for using expiring items
                    usesExpiringItems = true
                )
            }
            .sortedByDescending { it.priority }
    }

    private fun filterByDiet(recipe: Recipe, activeDiets: List<DietType>): Boolean {
        if (activeDiets.isEmpty() || activeDiets.contains(DietType.NONE)) return true
        return activeDiets.all { diet -> recipe.dietTags.contains(diet) }
    }

    private fun filterByAllergies(recipe: Recipe, allergies: Set<String>): Boolean {
        if (allergies.isEmpty()) return true
        return recipe.ingredients.none { ingredient ->
            allergies.any { allergen ->
                ingredient.name.lowercase().contains(allergen)
            }
        }
    }

    private fun calculatePriority(
        recipe: Recipe,
        inventory: List<InventoryItem>,
        matchPercent: Int
    ): Int {
        var priority = matchPercent

        // Boost recipes that use items expiring soon
        val expiringItems = inventory.filter { it.isExpiringSoon }
        val usesExpiring = recipe.ingredients.any { ingredient ->
            expiringItems.any { item ->
                item.name.lowercase().contains(ingredient.name.lowercase()) ||
                    ingredient.name.lowercase().contains(item.name.lowercase())
            }
        }
        if (usesExpiring) priority += 15

        // Slight boost for shorter cook times
        if (recipe.totalTimeMinutes <= 30) priority += 5

        // Boost for favorites
        if (recipe.isFavorite) priority += 10

        return priority
    }

    fun generateDefaultRecipes(): List<Recipe> {
        return listOf(
            Recipe(
                name = "Simple Pasta with Garlic and Oil",
                description = "Classic aglio e olio - simple, quick, and delicious.",
                instructions = "1. Cook pasta according to package directions.\n2. In a large pan, heat olive oil over medium heat.\n3. Add sliced garlic and red pepper flakes, cook until fragrant.\n4. Toss cooked pasta with the garlic oil.\n5. Season with salt, pepper, and fresh parsley.",
                ingredients = listOf(
                    RecipeIngredient("Pasta", 1.0, "lb"),
                    RecipeIngredient("Garlic", 6.0, "cloves"),
                    RecipeIngredient("Olive Oil", 0.25, "cup"),
                    RecipeIngredient("Red Pepper Flakes", 0.5, "tsp"),
                    RecipeIngredient("Parsley", 2.0, "tbsp"),
                    RecipeIngredient("Salt", 1.0, "tsp")
                ),
                servings = 4,
                prepTimeMinutes = 5,
                cookTimeMinutes = 15,
                calories = 420,
                dietTags = listOf(DietType.VEGAN, DietType.DAIRY_FREE),
                cuisineType = "Italian"
            ),
            Recipe(
                name = "Chicken Stir-Fry",
                description = "Quick and healthy chicken stir-fry with vegetables.",
                instructions = "1. Cut chicken into bite-sized pieces and season.\n2. Heat oil in wok or large pan over high heat.\n3. Cook chicken until golden, set aside.\n4. Stir-fry vegetables until crisp-tender.\n5. Return chicken to pan, add soy sauce and sesame oil.\n6. Serve over rice.",
                ingredients = listOf(
                    RecipeIngredient("Chicken Breast", 1.0, "lb"),
                    RecipeIngredient("Broccoli", 2.0, "cups"),
                    RecipeIngredient("Carrot", 2.0, "pcs"),
                    RecipeIngredient("Soy Sauce", 3.0, "tbsp"),
                    RecipeIngredient("Garlic", 3.0, "cloves"),
                    RecipeIngredient("Ginger", 1.0, "tbsp"),
                    RecipeIngredient("Sesame Oil", 1.0, "tsp"),
                    RecipeIngredient("Rice", 2.0, "cups")
                ),
                servings = 4,
                prepTimeMinutes = 15,
                cookTimeMinutes = 15,
                calories = 380,
                dietTags = listOf(DietType.DAIRY_FREE, DietType.HIGH_PROTEIN),
                cuisineType = "Asian"
            ),
            Recipe(
                name = "Greek Salad",
                description = "Fresh and light Mediterranean salad.",
                instructions = "1. Chop cucumber, tomatoes, and red onion.\n2. Add olives and cubed feta cheese.\n3. Dress with olive oil, lemon juice, and oregano.\n4. Toss gently and serve.",
                ingredients = listOf(
                    RecipeIngredient("Cucumber", 1.0, "pcs"),
                    RecipeIngredient("Tomato", 3.0, "pcs"),
                    RecipeIngredient("Red Onion", 0.5, "pcs"),
                    RecipeIngredient("Feta Cheese", 4.0, "oz"),
                    RecipeIngredient("Olives", 0.5, "cup"),
                    RecipeIngredient("Olive Oil", 3.0, "tbsp"),
                    RecipeIngredient("Lemon", 1.0, "pcs"),
                    RecipeIngredient("Oregano", 1.0, "tsp")
                ),
                servings = 2,
                prepTimeMinutes = 10,
                cookTimeMinutes = 0,
                calories = 280,
                dietTags = listOf(DietType.VEGETARIAN, DietType.MEDITERRANEAN, DietType.GLUTEN_FREE),
                cuisineType = "Greek"
            ),
            Recipe(
                name = "Black Bean Tacos",
                description = "Easy vegetarian tacos loaded with flavor.",
                instructions = "1. Heat black beans with cumin, chili powder, and garlic.\n2. Warm tortillas.\n3. Fill with beans, top with avocado, salsa, and cilantro.\n4. Squeeze lime juice on top.",
                ingredients = listOf(
                    RecipeIngredient("Black Beans", 2.0, "cans"),
                    RecipeIngredient("Tortilla", 8.0, "pcs"),
                    RecipeIngredient("Avocado", 2.0, "pcs"),
                    RecipeIngredient("Salsa", 0.5, "cup"),
                    RecipeIngredient("Lime", 2.0, "pcs"),
                    RecipeIngredient("Cilantro", 0.25, "cup"),
                    RecipeIngredient("Cumin", 1.0, "tsp"),
                    RecipeIngredient("Chili Powder", 1.0, "tsp")
                ),
                servings = 4,
                prepTimeMinutes = 10,
                cookTimeMinutes = 10,
                calories = 340,
                dietTags = listOf(DietType.VEGAN, DietType.DAIRY_FREE),
                cuisineType = "Mexican"
            ),
            Recipe(
                name = "Overnight Oats",
                description = "Easy make-ahead breakfast with oats and fruit.",
                instructions = "1. Combine oats, milk, and yogurt in a jar.\n2. Add honey and chia seeds.\n3. Refrigerate overnight.\n4. Top with fresh berries and nuts before serving.",
                ingredients = listOf(
                    RecipeIngredient("Oats", 0.5, "cup"),
                    RecipeIngredient("Milk", 0.5, "cup"),
                    RecipeIngredient("Yogurt", 0.25, "cup"),
                    RecipeIngredient("Honey", 1.0, "tbsp"),
                    RecipeIngredient("Chia Seeds", 1.0, "tbsp"),
                    RecipeIngredient("Blueberry", 0.25, "cup"),
                    RecipeIngredient("Almond", 2.0, "tbsp")
                ),
                servings = 1,
                prepTimeMinutes = 5,
                cookTimeMinutes = 0,
                calories = 350,
                dietTags = listOf(DietType.VEGETARIAN),
                cuisineType = "American"
            ),
            Recipe(
                name = "Salmon with Roasted Vegetables",
                description = "Healthy baked salmon with seasonal vegetables.",
                instructions = "1. Preheat oven to 400F.\n2. Place salmon fillets on a baking sheet.\n3. Season with lemon, dill, salt, and pepper.\n4. Arrange broccoli and asparagus around salmon.\n5. Drizzle with olive oil.\n6. Bake for 15-20 minutes.",
                ingredients = listOf(
                    RecipeIngredient("Salmon", 4.0, "fillets"),
                    RecipeIngredient("Broccoli", 2.0, "cups"),
                    RecipeIngredient("Asparagus", 1.0, "bunch"),
                    RecipeIngredient("Lemon", 1.0, "pcs"),
                    RecipeIngredient("Olive Oil", 2.0, "tbsp"),
                    RecipeIngredient("Garlic", 3.0, "cloves"),
                    RecipeIngredient("Dill", 1.0, "tbsp")
                ),
                servings = 4,
                prepTimeMinutes = 10,
                cookTimeMinutes = 20,
                calories = 420,
                dietTags = listOf(DietType.PESCATARIAN, DietType.GLUTEN_FREE, DietType.PALEO, DietType.MEDITERRANEAN, DietType.HIGH_PROTEIN),
                cuisineType = "American"
            ),
            Recipe(
                name = "Veggie Fried Rice",
                description = "Quick fried rice using leftover rice and fresh vegetables.",
                instructions = "1. Heat oil in a wok over high heat.\n2. Scramble eggs and set aside.\n3. Stir-fry diced vegetables until tender.\n4. Add cold rice and toss to combine.\n5. Add soy sauce and sesame oil.\n6. Mix in scrambled eggs and green onions.",
                ingredients = listOf(
                    RecipeIngredient("Rice", 3.0, "cups"),
                    RecipeIngredient("Egg", 3.0, "pcs"),
                    RecipeIngredient("Carrot", 1.0, "pcs"),
                    RecipeIngredient("Pea", 0.5, "cup"),
                    RecipeIngredient("Green Onion", 3.0, "pcs"),
                    RecipeIngredient("Soy Sauce", 2.0, "tbsp"),
                    RecipeIngredient("Sesame Oil", 1.0, "tsp"),
                    RecipeIngredient("Garlic", 2.0, "cloves")
                ),
                servings = 4,
                prepTimeMinutes = 10,
                cookTimeMinutes = 10,
                calories = 320,
                dietTags = listOf(DietType.VEGETARIAN, DietType.DAIRY_FREE),
                cuisineType = "Asian"
            ),
            Recipe(
                name = "Caprese Sandwich",
                description = "Simple Italian sandwich with fresh mozzarella and tomatoes.",
                instructions = "1. Slice bread, mozzarella, and tomatoes.\n2. Layer mozzarella and tomato on bread.\n3. Add fresh basil leaves.\n4. Drizzle with olive oil and balsamic vinegar.\n5. Season with salt and pepper.",
                ingredients = listOf(
                    RecipeIngredient("Bread", 2.0, "slices"),
                    RecipeIngredient("Mozzarella", 4.0, "oz"),
                    RecipeIngredient("Tomato", 1.0, "pcs"),
                    RecipeIngredient("Basil", 4.0, "leaves"),
                    RecipeIngredient("Olive Oil", 1.0, "tbsp"),
                    RecipeIngredient("Balsamic Vinegar", 1.0, "tbsp")
                ),
                servings = 1,
                prepTimeMinutes = 5,
                cookTimeMinutes = 0,
                calories = 450,
                dietTags = listOf(DietType.VEGETARIAN, DietType.MEDITERRANEAN),
                cuisineType = "Italian"
            ),
            Recipe(
                name = "Banana Smoothie Bowl",
                description = "Thick and creamy smoothie bowl topped with granola and fruit.",
                instructions = "1. Blend frozen bananas with milk until thick.\n2. Pour into a bowl.\n3. Top with granola, sliced strawberries, and chia seeds.\n4. Drizzle with honey.",
                ingredients = listOf(
                    RecipeIngredient("Banana", 2.0, "pcs"),
                    RecipeIngredient("Milk", 0.5, "cup"),
                    RecipeIngredient("Granola", 0.25, "cup"),
                    RecipeIngredient("Strawberry", 4.0, "pcs"),
                    RecipeIngredient("Chia Seeds", 1.0, "tbsp"),
                    RecipeIngredient("Honey", 1.0, "tbsp")
                ),
                servings = 1,
                prepTimeMinutes = 5,
                cookTimeMinutes = 0,
                calories = 310,
                dietTags = listOf(DietType.VEGETARIAN, DietType.GLUTEN_FREE),
                cuisineType = "American"
            ),
            Recipe(
                name = "Chicken Caesar Salad",
                description = "Classic Caesar salad with grilled chicken.",
                instructions = "1. Season and grill chicken breast.\n2. Chop romaine lettuce.\n3. Toss lettuce with Caesar dressing.\n4. Slice chicken and place on top.\n5. Add croutons and shaved parmesan.",
                ingredients = listOf(
                    RecipeIngredient("Chicken Breast", 2.0, "pcs"),
                    RecipeIngredient("Lettuce", 1.0, "head"),
                    RecipeIngredient("Parmesan", 0.25, "cup"),
                    RecipeIngredient("Croutons", 0.5, "cup"),
                    RecipeIngredient("Lemon", 1.0, "pcs"),
                    RecipeIngredient("Garlic", 2.0, "cloves"),
                    RecipeIngredient("Olive Oil", 3.0, "tbsp")
                ),
                servings = 2,
                prepTimeMinutes = 10,
                cookTimeMinutes = 15,
                calories = 480,
                dietTags = listOf(DietType.HIGH_PROTEIN),
                cuisineType = "American"
            ),
            Recipe(
                name = "Lentil Soup",
                description = "Hearty and nutritious lentil soup.",
                instructions = "1. Sauté onion, carrot, and celery in olive oil.\n2. Add garlic, cumin, and tomato paste.\n3. Add lentils and broth.\n4. Simmer until lentils are tender (25-30 min).\n5. Season and serve with lemon juice.",
                ingredients = listOf(
                    RecipeIngredient("Lentils", 1.0, "cup"),
                    RecipeIngredient("Onion", 1.0, "pcs"),
                    RecipeIngredient("Carrot", 2.0, "pcs"),
                    RecipeIngredient("Celery", 2.0, "stalks"),
                    RecipeIngredient("Garlic", 3.0, "cloves"),
                    RecipeIngredient("Tomato Paste", 2.0, "tbsp"),
                    RecipeIngredient("Cumin", 1.0, "tsp"),
                    RecipeIngredient("Olive Oil", 2.0, "tbsp"),
                    RecipeIngredient("Lemon", 1.0, "pcs")
                ),
                servings = 6,
                prepTimeMinutes = 10,
                cookTimeMinutes = 35,
                calories = 220,
                dietTags = listOf(DietType.VEGAN, DietType.GLUTEN_FREE, DietType.HIGH_PROTEIN, DietType.MEDITERRANEAN),
                cuisineType = "Mediterranean"
            ),
            Recipe(
                name = "Egg Scramble with Toast",
                description = "Quick protein-packed breakfast.",
                instructions = "1. Whisk eggs with salt and pepper.\n2. Melt butter in a pan over medium-low heat.\n3. Add eggs and stir gently until just set.\n4. Toast bread and serve alongside eggs.\n5. Top with cheese and chives if desired.",
                ingredients = listOf(
                    RecipeIngredient("Egg", 3.0, "pcs"),
                    RecipeIngredient("Butter", 1.0, "tbsp"),
                    RecipeIngredient("Bread", 2.0, "slices"),
                    RecipeIngredient("Cheese", 1.0, "oz"),
                    RecipeIngredient("Salt", 0.25, "tsp"),
                    RecipeIngredient("Pepper", 0.25, "tsp")
                ),
                servings = 1,
                prepTimeMinutes = 2,
                cookTimeMinutes = 5,
                calories = 380,
                dietTags = listOf(DietType.VEGETARIAN, DietType.HIGH_PROTEIN),
                cuisineType = "American"
            )
        )
    }
}

data class RecipeSuggestion(
    val recipe: Recipe,
    val matchPercentage: Int,
    val missingIngredients: List<RecipeIngredient>,
    val canMake: Boolean,
    val priority: Int,
    val usesExpiringItems: Boolean = false
)
