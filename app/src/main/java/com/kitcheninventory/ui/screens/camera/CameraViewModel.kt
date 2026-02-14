package com.kitcheninventory.ui.screens.camera

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.data.repository.InventoryRepository
import com.kitcheninventory.data.repository.FoodWasteRepository
import com.kitcheninventory.service.FoodRecognitionService
import com.kitcheninventory.service.RecognizedFood
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class CameraMode {
    ADD_TO_INVENTORY,
    REMOVE_FROM_INVENTORY
}

data class CameraUiState(
    val capturedImageUri: Uri? = null,
    val recognizedItems: List<RecognizedFood> = emptyList(),
    val selectedItems: Set<String> = emptySet(),
    val isProcessing: Boolean = false,
    val error: String? = null,
    val cameraMode: CameraMode = CameraMode.ADD_TO_INVENTORY,
    val showResultDialog: Boolean = false,
    val itemsSaved: Boolean = false,
    val selectedLocation: StorageLocation = StorageLocation.FRIDGE
)

@HiltViewModel
class CameraViewModel @Inject constructor(
    private val foodRecognitionService: FoodRecognitionService,
    private val inventoryRepository: InventoryRepository,
    private val foodWasteRepository: FoodWasteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    fun setCameraMode(mode: CameraMode) {
        _uiState.update { it.copy(cameraMode = mode) }
    }

    fun setStorageLocation(location: StorageLocation) {
        _uiState.update { it.copy(selectedLocation = location) }
    }

    fun onImageCaptured(context: Context, uri: Uri) {
        _uiState.update { it.copy(capturedImageUri = uri, isProcessing = true, error = null) }

        viewModelScope.launch {
            try {
                val results = foodRecognitionService.recognizeFood(context, uri)
                _uiState.update {
                    it.copy(
                        recognizedItems = results,
                        selectedItems = results.map { r -> r.name }.toSet(),
                        isProcessing = false,
                        showResultDialog = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isProcessing = false,
                        error = "Could not recognize food items. You can add them manually.",
                        showResultDialog = true
                    )
                }
            }
        }
    }

    fun toggleItemSelection(itemName: String) {
        _uiState.update { state ->
            val newSelection = state.selectedItems.toMutableSet()
            if (newSelection.contains(itemName)) {
                newSelection.remove(itemName)
            } else {
                newSelection.add(itemName)
            }
            state.copy(selectedItems = newSelection)
        }
    }

    fun addManualItem(name: String) {
        val category = foodRecognitionService.getCategoryForItem(name)
        val newItem = RecognizedFood(name = name, confidence = 1.0f, suggestedCategory = category)
        _uiState.update { state ->
            state.copy(
                recognizedItems = state.recognizedItems + newItem,
                selectedItems = state.selectedItems + name
            )
        }
    }

    fun saveToInventory() {
        val state = _uiState.value
        viewModelScope.launch {
            val items = state.recognizedItems
                .filter { it.name in state.selectedItems }
                .map { recognized ->
                    InventoryItem(
                        name = recognized.name,
                        category = recognized.suggestedCategory,
                        quantity = 1.0,
                        unit = MeasureUnit.PIECES,
                        location = state.selectedLocation,
                        imageUri = state.capturedImageUri?.toString()
                    )
                }
            inventoryRepository.addItems(items)
            _uiState.update { it.copy(itemsSaved = true) }
        }
    }

    fun removeFromInventory(wasteReason: WasteReason) {
        val state = _uiState.value
        viewModelScope.launch {
            // Log as food waste
            state.recognizedItems
                .filter { it.name in state.selectedItems }
                .forEach { recognized ->
                    val waste = FoodWaste(
                        itemName = recognized.name,
                        category = recognized.suggestedCategory,
                        quantity = 1.0,
                        unit = MeasureUnit.PIECES,
                        reason = wasteReason,
                        imageUri = state.capturedImageUri?.toString()
                    )
                    foodWasteRepository.addWaste(waste)
                }
            _uiState.update { it.copy(itemsSaved = true) }
        }
    }

    fun resetState() {
        _uiState.value = CameraUiState()
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun dismissResultDialog() {
        _uiState.update { it.copy(showResultDialog = false) }
    }
}
