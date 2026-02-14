package com.kitcheninventory.data.repository

import com.kitcheninventory.data.local.dao.DietPreferenceDao
import com.kitcheninventory.data.local.database.toDomain
import com.kitcheninventory.data.local.database.toEntity
import com.kitcheninventory.domain.model.DietPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DietRepository @Inject constructor(
    private val dietPreferenceDao: DietPreferenceDao
) {
    fun getAllPreferences(): Flow<List<DietPreference>> =
        dietPreferenceDao.getAllPreferences().map { prefs -> prefs.map { it.toDomain() } }

    fun getActivePreferences(): Flow<List<DietPreference>> =
        dietPreferenceDao.getActivePreferences().map { prefs -> prefs.map { it.toDomain() } }

    suspend fun getPreferenceById(id: Long): DietPreference? =
        dietPreferenceDao.getPreferenceById(id)?.toDomain()

    suspend fun addPreference(preference: DietPreference): Long =
        dietPreferenceDao.insertPreference(preference.toEntity())

    suspend fun updatePreference(preference: DietPreference) =
        dietPreferenceDao.updatePreference(preference.toEntity())

    suspend fun deletePreference(preference: DietPreference) =
        dietPreferenceDao.deletePreference(preference.toEntity())

    suspend fun toggleActive(preference: DietPreference) =
        dietPreferenceDao.updatePreference(
            preference.copy(isActive = !preference.isActive).toEntity()
        )
}
