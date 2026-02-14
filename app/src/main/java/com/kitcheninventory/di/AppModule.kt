package com.kitcheninventory.di

import android.content.Context
import androidx.room.Room
import com.kitcheninventory.data.local.dao.*
import com.kitcheninventory.data.local.database.KitchenDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KitchenDatabase {
        return Room.databaseBuilder(
            context,
            KitchenDatabase::class.java,
            "kitchen_inventory_db"
        ).build()
    }

    @Provides
    fun provideInventoryDao(database: KitchenDatabase): InventoryDao {
        return database.inventoryDao()
    }

    @Provides
    fun provideRecipeDao(database: KitchenDatabase): RecipeDao {
        return database.recipeDao()
    }

    @Provides
    fun provideMealPlanDao(database: KitchenDatabase): MealPlanDao {
        return database.mealPlanDao()
    }

    @Provides
    fun provideFoodWasteDao(database: KitchenDatabase): FoodWasteDao {
        return database.foodWasteDao()
    }

    @Provides
    fun provideDietPreferenceDao(database: KitchenDatabase): DietPreferenceDao {
        return database.dietPreferenceDao()
    }
}
