package com.kitcheninventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "food_waste")
data class FoodWasteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val itemName: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val reason: String, // expired, spoiled, leftover, overcooked, other
    val dateWasted: LocalDate,
    val estimatedCost: Double = 0.0,
    val imageUri: String? = null
)
