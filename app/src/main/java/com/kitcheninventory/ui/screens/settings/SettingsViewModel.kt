package com.kitcheninventory.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.data.repository.DietRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val dietPreferences: List<DietPreference> = emptyList(),
    val showAddDietDialog: Boolean = false,
    val editingPreference: DietPreference? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dietRepository: DietRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            dietRepository.getAllPreferences().collect { prefs ->
                _uiState.update { it.copy(dietPreferences = prefs, isLoading = false) }
            }
        }
    }

    fun showAddDietDialog() {
        _uiState.update { it.copy(showAddDietDialog = true, editingPreference = null) }
    }

    fun showEditDietDialog(preference: DietPreference) {
        _uiState.update { it.copy(showAddDietDialog = true, editingPreference = preference) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(showAddDietDialog = false, editingPreference = null) }
    }

    fun addDietPreference(preference: DietPreference) {
        viewModelScope.launch {
            dietRepository.addPreference(preference)
            _uiState.update { it.copy(showAddDietDialog = false) }
        }
    }

    fun updateDietPreference(preference: DietPreference) {
        viewModelScope.launch {
            dietRepository.updatePreference(preference)
            _uiState.update { it.copy(showAddDietDialog = false, editingPreference = null) }
        }
    }

    fun toggleActive(preference: DietPreference) {
        viewModelScope.launch {
            dietRepository.toggleActive(preference)
        }
    }

    fun deletePreference(preference: DietPreference) {
        viewModelScope.launch {
            dietRepository.deletePreference(preference)
        }
    }
}
