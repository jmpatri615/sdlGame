package com.kitcheninventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diet_preferences")
data class DietPreferenceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dietType: String, // vegan, vegetarian, keto, paleo, gluten-free, dairy-free, low-carb, mediterranean
    val isActive: Boolean = true,
    val allergies: String = "", // comma-separated allergens
    val calorieTarget: Int = 0,
    val notes: String = ""
)
