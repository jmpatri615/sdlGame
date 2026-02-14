package com.kitcheninventory.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kitcheninventory.data.local.dao.*
import com.kitcheninventory.data.local.entity.*

@Database(
    entities = [
        InventoryItemEntity::class,
        RecipeEntity::class,
        MealPlanEntity::class,
        FoodWasteEntity::class,
        DietPreferenceEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class KitchenDatabase : RoomDatabase() {
    abstract fun inventoryDao(): InventoryDao
    abstract fun recipeDao(): RecipeDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun foodWasteDao(): FoodWasteDao
    abstract fun dietPreferenceDao(): DietPreferenceDao
}
