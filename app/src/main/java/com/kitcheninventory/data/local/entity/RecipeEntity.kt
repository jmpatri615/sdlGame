package com.kitcheninventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val instructions: String,
    val ingredientsJson: String, // JSON list of RecipeIngredient
    val servings: Int,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val calories: Int = 0,
    val dietTags: String, // comma-separated: vegan, keto, gluten-free, etc.
    val cuisineType: String = "",
    val imageUri: String? = null,
    val isFavorite: Boolean = false
)
