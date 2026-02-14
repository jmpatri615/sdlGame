package com.kitcheninventory.ui.screens.foodwaste

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.data.repository.FoodWasteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FoodWasteUiState(
    val wasteItems: List<FoodWaste> = emptyList(),
    val wasteStats: WasteStats? = null,
    val isLoading: Boolean = true,
    val showAddWasteDialog: Boolean = false,
    val showStatsView: Boolean = false
)

@HiltViewModel
class FoodWasteViewModel @Inject constructor(
    private val foodWasteRepository: FoodWasteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FoodWasteUiState())
    val uiState: StateFlow<FoodWasteUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            foodWasteRepository.getAllWaste().collect { items ->
                _uiState.update { it.copy(wasteItems = items, isLoading = false) }
            }
        }
        viewModelScope.launch {
            foodWasteRepository.getWasteStats().collect { stats ->
                _uiState.update { it.copy(wasteStats = stats) }
            }
        }
    }

    fun showAddWasteDialog() {
        _uiState.update { it.copy(showAddWasteDialog = true) }
    }

    fun dismissAddWasteDialog() {
        _uiState.update { it.copy(showAddWasteDialog = false) }
    }

    fun addWaste(waste: FoodWaste) {
        viewModelScope.launch {
            foodWasteRepository.addWaste(waste)
            _uiState.update { it.copy(showAddWasteDialog = false) }
        }
    }

    fun deleteWaste(waste: FoodWaste) {
        viewModelScope.launch {
            foodWasteRepository.deleteWaste(waste)
        }
    }

    fun toggleStatsView() {
        _uiState.update { it.copy(showStatsView = !it.showStatsView) }
    }
}
