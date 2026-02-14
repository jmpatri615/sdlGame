package com.kitcheninventory.data.local.dao

import androidx.room.*
import com.kitcheninventory.data.local.entity.FoodWasteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodWasteDao {
    @Query("SELECT * FROM food_waste ORDER BY dateWasted DESC")
    fun getAllWaste(): Flow<List<FoodWasteEntity>>

    @Query("SELECT * FROM food_waste WHERE dateWasted BETWEEN :startDate AND :endDate ORDER BY dateWasted DESC")
    fun getWasteForDateRange(startDate: String, endDate: String): Flow<List<FoodWasteEntity>>

    @Query("SELECT * FROM food_waste WHERE id = :id")
    suspend fun getWasteById(id: Long): FoodWasteEntity?

    @Query("SELECT category, COUNT(*) as count FROM food_waste GROUP BY category ORDER BY count DESC")
    fun getWasteCountByCategory(): Flow<List<WasteCategoryCount>>

    @Query("SELECT reason, COUNT(*) as count FROM food_waste GROUP BY reason ORDER BY count DESC")
    fun getWasteCountByReason(): Flow<List<WasteReasonCount>>

    @Query("SELECT SUM(estimatedCost) FROM food_waste")
    fun getTotalWasteCost(): Flow<Double?>

    @Query("SELECT SUM(estimatedCost) FROM food_waste WHERE dateWasted BETWEEN :startDate AND :endDate")
    fun getWasteCostForDateRange(startDate: String, endDate: String): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaste(waste: FoodWasteEntity): Long

    @Update
    suspend fun updateWaste(waste: FoodWasteEntity)

    @Delete
    suspend fun deleteWaste(waste: FoodWasteEntity)
}

data class WasteCategoryCount(
    val category: String,
    val count: Int
)

data class WasteReasonCount(
    val reason: String,
    val count: Int
)
