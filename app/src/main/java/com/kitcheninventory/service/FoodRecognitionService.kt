package com.kitcheninventory.service

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.kitcheninventory.domain.model.FoodCategory
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class RecognizedFood(
    val name: String,
    val confidence: Float,
    val suggestedCategory: FoodCategory
)

@Singleton
class FoodRecognitionService @Inject constructor() {

    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.5f)
            .build()
    )

    // Map of ML Kit labels to food categories
    private val foodLabelMap = mapOf(
        // Produce
        "fruit" to FoodCategory.PRODUCE,
        "apple" to FoodCategory.PRODUCE,
        "banana" to FoodCategory.PRODUCE,
        "orange" to FoodCategory.PRODUCE,
        "tomato" to FoodCategory.PRODUCE,
        "vegetable" to FoodCategory.PRODUCE,
        "broccoli" to FoodCategory.PRODUCE,
        "carrot" to FoodCategory.PRODUCE,
        "lettuce" to FoodCategory.PRODUCE,
        "onion" to FoodCategory.PRODUCE,
        "potato" to FoodCategory.PRODUCE,
        "pepper" to FoodCategory.PRODUCE,
        "mushroom" to FoodCategory.PRODUCE,
        "avocado" to FoodCategory.PRODUCE,
        "lemon" to FoodCategory.PRODUCE,
        "lime" to FoodCategory.PRODUCE,
        "strawberry" to FoodCategory.PRODUCE,
        "blueberry" to FoodCategory.PRODUCE,
        "grape" to FoodCategory.PRODUCE,
        "cucumber" to FoodCategory.PRODUCE,
        "spinach" to FoodCategory.PRODUCE,
        "kale" to FoodCategory.PRODUCE,
        "celery" to FoodCategory.PRODUCE,
        "corn" to FoodCategory.PRODUCE,
        "garlic" to FoodCategory.PRODUCE,
        "ginger" to FoodCategory.PRODUCE,
        "pear" to FoodCategory.PRODUCE,
        "peach" to FoodCategory.PRODUCE,
        "watermelon" to FoodCategory.PRODUCE,
        "pineapple" to FoodCategory.PRODUCE,
        "mango" to FoodCategory.PRODUCE,
        "zucchini" to FoodCategory.PRODUCE,
        "eggplant" to FoodCategory.PRODUCE,
        "cabbage" to FoodCategory.PRODUCE,
        "cauliflower" to FoodCategory.PRODUCE,
        "asparagus" to FoodCategory.PRODUCE,
        "green bean" to FoodCategory.PRODUCE,
        "pea" to FoodCategory.PRODUCE,

        // Dairy
        "milk" to FoodCategory.DAIRY,
        "cheese" to FoodCategory.DAIRY,
        "yogurt" to FoodCategory.DAIRY,
        "butter" to FoodCategory.DAIRY,
        "cream" to FoodCategory.DAIRY,
        "egg" to FoodCategory.DAIRY,
        "sour cream" to FoodCategory.DAIRY,

        // Meat
        "meat" to FoodCategory.MEAT,
        "chicken" to FoodCategory.MEAT,
        "beef" to FoodCategory.MEAT,
        "pork" to FoodCategory.MEAT,
        "turkey" to FoodCategory.MEAT,
        "ham" to FoodCategory.MEAT,
        "bacon" to FoodCategory.MEAT,
        "sausage" to FoodCategory.MEAT,
        "steak" to FoodCategory.MEAT,

        // Seafood
        "fish" to FoodCategory.SEAFOOD,
        "salmon" to FoodCategory.SEAFOOD,
        "tuna" to FoodCategory.SEAFOOD,
        "shrimp" to FoodCategory.SEAFOOD,
        "crab" to FoodCategory.SEAFOOD,
        "lobster" to FoodCategory.SEAFOOD,

        // Grains
        "bread" to FoodCategory.GRAINS,
        "rice" to FoodCategory.GRAINS,
        "cereal" to FoodCategory.GRAINS,
        "oat" to FoodCategory.GRAINS,
        "tortilla" to FoodCategory.GRAINS,
        "bagel" to FoodCategory.GRAINS,
        "muffin" to FoodCategory.GRAINS,
        "roll" to FoodCategory.GRAINS,
        "cracker" to FoodCategory.GRAINS,

        // Canned
        "can" to FoodCategory.CANNED,
        "canned food" to FoodCategory.CANNED,
        "soup" to FoodCategory.CANNED,
        "beans" to FoodCategory.CANNED,

        // Condiments
        "sauce" to FoodCategory.CONDIMENTS,
        "ketchup" to FoodCategory.CONDIMENTS,
        "mustard" to FoodCategory.CONDIMENTS,
        "mayonnaise" to FoodCategory.CONDIMENTS,
        "dressing" to FoodCategory.CONDIMENTS,
        "soy sauce" to FoodCategory.CONDIMENTS,
        "hot sauce" to FoodCategory.CONDIMENTS,
        "salsa" to FoodCategory.CONDIMENTS,

        // Beverages
        "juice" to FoodCategory.BEVERAGES,
        "water" to FoodCategory.BEVERAGES,
        "soda" to FoodCategory.BEVERAGES,
        "coffee" to FoodCategory.BEVERAGES,
        "tea" to FoodCategory.BEVERAGES,
        "beer" to FoodCategory.BEVERAGES,
        "wine" to FoodCategory.BEVERAGES,
        "bottle" to FoodCategory.BEVERAGES,

        // Snacks
        "chips" to FoodCategory.SNACKS,
        "cookie" to FoodCategory.SNACKS,
        "candy" to FoodCategory.SNACKS,
        "chocolate" to FoodCategory.SNACKS,
        "popcorn" to FoodCategory.SNACKS,
        "granola bar" to FoodCategory.SNACKS,

        // Pasta
        "pasta" to FoodCategory.PASTA,
        "noodle" to FoodCategory.PASTA,
        "spaghetti" to FoodCategory.PASTA,
        "macaroni" to FoodCategory.PASTA,

        // Baking
        "flour" to FoodCategory.BAKING,
        "sugar" to FoodCategory.BAKING,
        "baking" to FoodCategory.BAKING,

        // Oils
        "oil" to FoodCategory.OILS,
        "olive oil" to FoodCategory.OILS,
        "vinegar" to FoodCategory.OILS,

        // Spices
        "spice" to FoodCategory.SPICES,
        "herb" to FoodCategory.SPICES,
        "salt" to FoodCategory.SPICES,
        "pepper spice" to FoodCategory.SPICES,
        "cinnamon" to FoodCategory.SPICES,

        // Nuts
        "nut" to FoodCategory.NUTS,
        "almond" to FoodCategory.NUTS,
        "peanut" to FoodCategory.NUTS,
        "walnut" to FoodCategory.NUTS,
        "cashew" to FoodCategory.NUTS,

        // Legumes
        "lentil" to FoodCategory.LEGUMES,
        "chickpea" to FoodCategory.LEGUMES
    )

    // Generic food-related labels from ML Kit
    private val foodRelatedLabels = setOf(
        "food", "produce", "fruit", "vegetable", "meat", "dairy", "seafood",
        "baked goods", "snack", "drink", "beverage", "grocery", "ingredient",
        "natural foods", "whole food", "fast food", "cuisine", "dish",
        "breakfast", "lunch", "dinner", "meal"
    )

    suspend fun recognizeFood(context: Context, imageUri: Uri): List<RecognizedFood> {
        return suspendCancellableCoroutine { continuation ->
            try {
                val image = InputImage.fromFilePath(context, imageUri)
                labeler.process(image)
                    .addOnSuccessListener { labels ->
                        val recognizedFoods = labels
                            .filter { label ->
                                val labelLower = label.text.lowercase()
                                foodLabelMap.containsKey(labelLower) ||
                                    foodRelatedLabels.any { labelLower.contains(it) }
                            }
                            .map { label ->
                                val labelLower = label.text.lowercase()
                                val category = foodLabelMap[labelLower]
                                    ?: foodLabelMap.entries.find { (key, _) -> labelLower.contains(key) }?.value
                                    ?: FoodCategory.OTHER

                                RecognizedFood(
                                    name = label.text.replaceFirstChar { it.uppercase() },
                                    confidence = label.confidence,
                                    suggestedCategory = category
                                )
                            }
                            .sortedByDescending { it.confidence }

                        continuation.resume(recognizedFoods)
                    }
                    .addOnFailureListener { e ->
                        continuation.resumeWithException(e)
                    }
            } catch (e: Exception) {
                continuation.resumeWithException(e)
            }
        }
    }

    fun getCategoryForItem(itemName: String): FoodCategory {
        val nameLower = itemName.lowercase()
        return foodLabelMap[nameLower]
            ?: foodLabelMap.entries.find { (key, _) -> nameLower.contains(key) || key.contains(nameLower) }?.value
            ?: FoodCategory.OTHER
    }
}
