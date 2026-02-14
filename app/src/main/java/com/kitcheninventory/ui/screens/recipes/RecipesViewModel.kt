package com.kitcheninventory.ui.screens.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.data.repository.InventoryRepository
import com.kitcheninventory.data.repository.RecipeRepository
import com.kitcheninventory.data.repository.DietRepository
import com.kitcheninventory.service.RecipeSuggestion
import com.kitcheninventory.service.RecipeSuggestionEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipesUiState(
    val allRecipes: List<Recipe> = emptyList(),
    val suggestions: List<RecipeSuggestion> = emptyList(),
    val expiringSuggestions: List<RecipeSuggestion> = emptyList(),
    val searchQuery: String = "",
    val filteredRecipes: List<Recipe> = emptyList(),
    val selectedRecipe: Recipe? = null,
    val showOnlyMakeable: Boolean = false,
    val isLoading: Boolean = true,
    val showAddRecipeDialog: Boolean = false,
    val showRecipeDetail: Boolean = false
)

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val inventoryRepository: InventoryRepository,
    private val dietRepository: DietRepository,
    private val suggestionEngine: RecipeSuggestionEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipesUiState())
    val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed default recipes if empty
            recipeRepository.getAllRecipes().first().let { recipes ->
                if (recipes.isEmpty()) {
                    recipeRepository.addRecipes(suggestionEngine.generateDefaultRecipes())
                }
            }
        }

        viewModelScope.launch {
            combine(
                recipeRepository.getAllRecipes(),
                inventoryRepository.getAllItems(),
                dietRepository.getActivePreferences()
            ) { recipes, inventory, dietPrefs ->
                Triple(recipes, inventory, dietPrefs)
            }.collect { (recipes, inventory, dietPrefs) ->
                val suggestions = suggestionEngine.suggestRecipes(recipes, inventory, dietPrefs)
                val expiringSuggestions = suggestionEngine.suggestUsingExpiringItems(recipes, inventory)

                _uiState.update { state ->
                    state.copy(
                        allRecipes = recipes,
                        suggestions = suggestions,
                        expiringSuggestions = expiringSuggestions,
                        filteredRecipes = filterRecipes(recipes, suggestions, state),
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredRecipes = filterRecipes(state.allRecipes, state.suggestions, state.copy(searchQuery = query))
            )
        }
    }

    fun toggleShowMakeable() {
        _uiState.update { state ->
            val newState = state.copy(showOnlyMakeable = !state.showOnlyMakeable)
            newState.copy(filteredRecipes = filterRecipes(state.allRecipes, state.suggestions, newState))
        }
    }

    fun selectRecipe(recipe: Recipe) {
        _uiState.update { it.copy(selectedRecipe = recipe, showRecipeDetail = true) }
    }

    fun dismissRecipeDetail() {
        _uiState.update { it.copy(showRecipeDetail = false, selectedRecipe = null) }
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.toggleFavorite(recipe)
        }
    }

    fun showAddRecipeDialog() {
        _uiState.update { it.copy(showAddRecipeDialog = true) }
    }

    fun dismissAddRecipeDialog() {
        _uiState.update { it.copy(showAddRecipeDialog = false) }
    }

    fun addRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.addRecipe(recipe)
            _uiState.update { it.copy(showAddRecipeDialog = false) }
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipe)
        }
    }

    fun getSuggestionForRecipe(recipe: Recipe): RecipeSuggestion? {
        return _uiState.value.suggestions.find { it.recipe.id == recipe.id }
    }

    private fun filterRecipes(
        recipes: List<Recipe>,
        suggestions: List<RecipeSuggestion>,
        state: RecipesUiState
    ): List<Recipe> {
        return recipes.filter { recipe ->
            val matchesSearch = state.searchQuery.isBlank() ||
                recipe.name.contains(state.searchQuery, ignoreCase = true) ||
                recipe.cuisineType.contains(state.searchQuery, ignoreCase = true) ||
                recipe.ingredients.any { it.name.contains(state.searchQuery, ignoreCase = true) }

            val matchesMakeable = !state.showOnlyMakeable ||
                suggestions.find { it.recipe.id == recipe.id }?.canMake == true

            matchesSearch && matchesMakeable
        }
    }
}
