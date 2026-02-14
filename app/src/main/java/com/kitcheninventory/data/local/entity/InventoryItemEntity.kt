package com.kitcheninventory.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val category: String,
    val quantity: Double,
    val unit: String,
    val location: String, // fridge, pantry, cabinet, freezer
    val dateAdded: LocalDate,
    val expirationDate: LocalDate? = null,
    val imageUri: String? = null,
    val notes: String = ""
)
