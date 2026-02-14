package com.kitcheninventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "meal_plans")
data class MealPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val mealType: String, // breakfast, lunch, dinner, snack
    val recipeId: Long,
    val recipeName: String,
    val servings: Int = 1,
    val isCompleted: Boolean = false,
    val notes: String = ""
)
