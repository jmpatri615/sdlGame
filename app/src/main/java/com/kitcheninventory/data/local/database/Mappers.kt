package com.kitcheninventory.data.local.database

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.kitcheninventory.data.local.entity.*
import com.kitcheninventory.domain.model.*

private val gson = Gson()

// InventoryItem mappers
fun InventoryItemEntity.toDomain(): InventoryItem = InventoryItem(
    id = id,
    name = name,
    category = FoodCategory.entries.find { it.displayName == category } ?: FoodCategory.OTHER,
    quantity = quantity,
    unit = MeasureUnit.entries.find { it.displayName == unit } ?: MeasureUnit.PIECES,
    location = StorageLocation.entries.find { it.displayName == location } ?: StorageLocation.OTHER,
    dateAdded = dateAdded,
    expirationDate = expirationDate,
    imageUri = imageUri,
    notes = notes
)

fun InventoryItem.toEntity(): InventoryItemEntity = InventoryItemEntity(
    id = id,
    name = name,
    category = category.displayName,
    quantity = quantity,
    unit = unit.displayName,
    location = location.displayName,
    dateAdded = dateAdded,
    expirationDate = expirationDate,
    imageUri = imageUri,
    notes = notes
)

// Recipe mappers
fun RecipeEntity.toDomain(): Recipe {
    val ingredientType = object : TypeToken<List<RecipeIngredient>>() {}.type
    val ingredients: List<RecipeIngredient> = try {
        gson.fromJson(ingredientsJson, ingredientType) ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }
    val diets = dietTags.split(",").mapNotNull { tag ->
        DietType.entries.find { it.displayName.equals(tag.trim(), ignoreCase = true) }
    }
    return Recipe(
        id = id,
        name = name,
        description = description,
        instructions = instructions,
        ingredients = ingredients,
        servings = servings,
        prepTimeMinutes = prepTimeMinutes,
        cookTimeMinutes = cookTimeMinutes,
        calories = calories,
        dietTags = diets,
        cuisineType = cuisineType,
        imageUri = imageUri,
        isFavorite = isFavorite
    )
}

fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
    id = id,
    name = name,
    description = description,
    instructions = instructions,
    ingredientsJson = gson.toJson(ingredients),
    servings = servings,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    calories = calories,
    dietTags = dietTags.joinToString(",") { it.displayName },
    cuisineType = cuisineType,
    imageUri = imageUri,
    isFavorite = isFavorite
)

// MealPlan mappers
fun MealPlanEntity.toDomain(): MealPlan = MealPlan(
    id = id,
    date = date,
    mealType = MealType.entries.find { it.displayName.equals(mealType, ignoreCase = true) } ?: MealType.DINNER,
    recipeId = recipeId,
    recipeName = recipeName,
    servings = servings,
    isCompleted = isCompleted,
    notes = notes
)

fun MealPlan.toEntity(): MealPlanEntity = MealPlanEntity(
    id = id,
    date = date,
    mealType = mealType.displayName,
    recipeId = recipeId,
    recipeName = recipeName,
    servings = servings,
    isCompleted = isCompleted,
    notes = notes
)

// FoodWaste mappers
fun FoodWasteEntity.toDomain(): FoodWaste = FoodWaste(
    id = id,
    itemName = itemName,
    category = FoodCategory.entries.find { it.displayName == category } ?: FoodCategory.OTHER,
    quantity = quantity,
    unit = MeasureUnit.entries.find { it.displayName == unit } ?: MeasureUnit.PIECES,
    reason = WasteReason.entries.find { it.displayName == reason } ?: WasteReason.OTHER,
    dateWasted = dateWasted,
    estimatedCost = estimatedCost,
    imageUri = imageUri
)

fun FoodWaste.toEntity(): FoodWasteEntity = FoodWasteEntity(
    id = id,
    itemName = itemName,
    category = category.displayName,
    quantity = quantity,
    unit = unit.displayName,
    reason = reason.displayName,
    dateWasted = dateWasted,
    estimatedCost = estimatedCost,
    imageUri = imageUri
)

// DietPreference mappers
fun DietPreferenceEntity.toDomain(): DietPreference = DietPreference(
    id = id,
    dietType = DietType.entries.find { it.displayName.equals(dietType, ignoreCase = true) } ?: DietType.NONE,
    isActive = isActive,
    allergies = if (allergies.isBlank()) emptyList() else allergies.split(",").map { it.trim() },
    calorieTarget = calorieTarget,
    notes = notes
)

fun DietPreference.toEntity(): DietPreferenceEntity = DietPreferenceEntity(
    id = id,
    dietType = dietType.displayName,
    isActive = isActive,
    allergies = allergies.joinToString(","),
    calorieTarget = calorieTarget,
    notes = notes
)
