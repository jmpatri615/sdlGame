package com.kitcheninventory.data.local.dao

import androidx.room.*
import com.kitcheninventory.data.local.entity.DietPreferenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DietPreferenceDao {
    @Query("SELECT * FROM diet_preferences ORDER BY dietType ASC")
    fun getAllPreferences(): Flow<List<DietPreferenceEntity>>

    @Query("SELECT * FROM diet_preferences WHERE isActive = 1")
    fun getActivePreferences(): Flow<List<DietPreferenceEntity>>

    @Query("SELECT * FROM diet_preferences WHERE id = :id")
    suspend fun getPreferenceById(id: Long): DietPreferenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreference(preference: DietPreferenceEntity): Long

    @Update
    suspend fun updatePreference(preference: DietPreferenceEntity)

    @Delete
    suspend fun deletePreference(preference: DietPreferenceEntity)

    @Query("DELETE FROM diet_preferences")
    suspend fun deleteAllPreferences()
}
