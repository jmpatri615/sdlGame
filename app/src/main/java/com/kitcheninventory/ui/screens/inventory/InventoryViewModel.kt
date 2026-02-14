package com.kitcheninventory.ui.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.data.repository.InventoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class InventoryUiState(
    val items: List<InventoryItem> = emptyList(),
    val filteredItems: List<InventoryItem> = emptyList(),
    val searchQuery: String = "",
    val selectedLocation: StorageLocation? = null,
    val selectedCategory: FoodCategory? = null,
    val showExpiringSoon: Boolean = false,
    val itemCount: Int = 0,
    val isLoading: Boolean = true,
    val showAddDialog: Boolean = false,
    val editingItem: InventoryItem? = null
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val inventoryRepository: InventoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            inventoryRepository.getAllItems().collect { items ->
                _uiState.update { state ->
                    state.copy(
                        items = items,
                        filteredItems = filterItems(items, state),
                        itemCount = items.size,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            val filtered = filterItems(state.items, state.copy(searchQuery = query))
            state.copy(searchQuery = query, filteredItems = filtered)
        }
    }

    fun onLocationFilter(location: StorageLocation?) {
        _uiState.update { state ->
            val newState = state.copy(selectedLocation = location)
            newState.copy(filteredItems = filterItems(state.items, newState))
        }
    }

    fun onCategoryFilter(category: FoodCategory?) {
        _uiState.update { state ->
            val newState = state.copy(selectedCategory = category)
            newState.copy(filteredItems = filterItems(state.items, newState))
        }
    }

    fun toggleExpiringSoon() {
        _uiState.update { state ->
            val newState = state.copy(showExpiringSoon = !state.showExpiringSoon)
            newState.copy(filteredItems = filterItems(state.items, newState))
        }
    }

    fun showAddDialog() {
        _uiState.update { it.copy(showAddDialog = true, editingItem = null) }
    }

    fun showEditDialog(item: InventoryItem) {
        _uiState.update { it.copy(showAddDialog = true, editingItem = item) }
    }

    fun dismissDialog() {
        _uiState.update { it.copy(showAddDialog = false, editingItem = null) }
    }

    fun addItem(
        name: String,
        category: FoodCategory,
        quantity: Double,
        unit: MeasureUnit,
        location: StorageLocation,
        expirationDate: LocalDate?,
        notes: String,
        imageUri: String?
    ) {
        viewModelScope.launch {
            val item = InventoryItem(
                name = name,
                category = category,
                quantity = quantity,
                unit = unit,
                location = location,
                expirationDate = expirationDate,
                notes = notes,
                imageUri = imageUri
            )
            inventoryRepository.addItem(item)
            _uiState.update { it.copy(showAddDialog = false) }
        }
    }

    fun updateItem(item: InventoryItem) {
        viewModelScope.launch {
            inventoryRepository.updateItem(item)
            _uiState.update { it.copy(showAddDialog = false, editingItem = null) }
        }
    }

    fun deleteItem(item: InventoryItem) {
        viewModelScope.launch {
            inventoryRepository.deleteItem(item)
        }
    }

    fun updateQuantity(item: InventoryItem, newQuantity: Double) {
        viewModelScope.launch {
            if (newQuantity <= 0) {
                inventoryRepository.deleteItem(item)
            } else {
                inventoryRepository.updateItem(item.copy(quantity = newQuantity))
            }
        }
    }

    private fun filterItems(items: List<InventoryItem>, state: InventoryUiState): List<InventoryItem> {
        return items.filter { item ->
            val matchesSearch = state.searchQuery.isBlank() ||
                item.name.contains(state.searchQuery, ignoreCase = true) ||
                item.category.displayName.contains(state.searchQuery, ignoreCase = true)

            val matchesLocation = state.selectedLocation == null ||
                item.location == state.selectedLocation

            val matchesCategory = state.selectedCategory == null ||
                item.category == state.selectedCategory

            val matchesExpiring = !state.showExpiringSoon ||
                item.isExpiringSoon || item.isExpired

            matchesSearch && matchesLocation && matchesCategory && matchesExpiring
        }
    }
}
