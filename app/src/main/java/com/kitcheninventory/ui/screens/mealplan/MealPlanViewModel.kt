package com.kitcheninventory.ui.screens.mealplan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.data.repository.*
import com.kitcheninventory.service.MealPlanGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class MealPlanUiState(
    val weeklyPlan: WeeklyMealPlan? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val weekStartDate: LocalDate = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
    val todaysMeals: List<MealPlan> = emptyList(),
    val isLoading: Boolean = true,
    val showAddMealDialog: Boolean = false,
    val selectedMealType: MealType = MealType.DINNER,
    val availableRecipes: List<Recipe> = emptyList(),
    val shoppingList: List<RecipeIngredient> = emptyList(),
    val showShoppingList: Boolean = false
)

@HiltViewModel
class MealPlanViewModel @Inject constructor(
    private val mealPlanRepository: MealPlanRepository,
    private val recipeRepository: RecipeRepository,
    private val inventoryRepository: InventoryRepository,
    private val dietRepository: DietRepository,
    private val mealPlanGenerator: MealPlanGenerator
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealPlanUiState())
    val uiState: StateFlow<MealPlanUiState> = _uiState.asStateFlow()

    init {
        loadMealPlan()
        loadRecipes()
    }

    private fun loadMealPlan() {
        viewModelScope.launch {
            val weekStart = _uiState.value.weekStartDate
            mealPlanRepository.getMealPlansForWeek(weekStart).collect { weeklyPlan ->
                _uiState.update { state ->
                    val todaysMeals = weeklyPlan.meals[LocalDate.now()] ?: emptyList()
                    state.copy(
                        weeklyPlan = weeklyPlan,
                        todaysMeals = todaysMeals,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun loadRecipes() {
        viewModelScope.launch {
            recipeRepository.getAllRecipes().collect { recipes ->
                _uiState.update { it.copy(availableRecipes = recipes) }
            }
        }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun navigateWeek(forward: Boolean) {
        _uiState.update { state ->
            val newStart = if (forward) {
                state.weekStartDate.plusWeeks(1)
            } else {
                state.weekStartDate.minusWeeks(1)
            }
            state.copy(weekStartDate = newStart, isLoading = true)
        }
        loadMealPlan()
    }

    fun showAddMealDialog(mealType: MealType) {
        _uiState.update { it.copy(showAddMealDialog = true, selectedMealType = mealType) }
    }

    fun dismissAddMealDialog() {
        _uiState.update { it.copy(showAddMealDialog = false) }
    }

    fun addMealToPlan(recipe: Recipe, date: LocalDate, mealType: MealType) {
        viewModelScope.launch {
            val mealPlan = MealPlan(
                date = date,
                mealType = mealType,
                recipeId = recipe.id,
                recipeName = recipe.name,
                servings = recipe.servings
            )
            mealPlanRepository.addMealPlan(mealPlan)
            _uiState.update { it.copy(showAddMealDialog = false) }
        }
    }

    fun toggleMealCompleted(mealPlan: MealPlan) {
        viewModelScope.launch {
            mealPlanRepository.toggleCompleted(mealPlan)
        }
    }

    fun deleteMeal(mealPlan: MealPlan) {
        viewModelScope.launch {
            mealPlanRepository.deleteMealPlan(mealPlan)
        }
    }

    fun autoGeneratePlan() {
        viewModelScope.launch {
            val recipes = recipeRepository.getAllRecipes().first()
            val inventory = inventoryRepository.getAllItems().first()
            val diets = dietRepository.getActivePreferences().first()
            val weekStart = _uiState.value.weekStartDate

            // Clear existing plan for the week
            mealPlanRepository.clearWeek(weekStart)

            // Generate new plan
            val plans = mealPlanGenerator.generateWeeklyPlan(
                recipes = recipes,
                inventory = inventory,
                dietPreferences = diets,
                startDate = weekStart
            )
            mealPlanRepository.addMealPlans(plans)
        }
    }

    fun generateShoppingList() {
        viewModelScope.launch {
            val weeklyPlan = _uiState.value.weeklyPlan ?: return@launch
            val recipes = recipeRepository.getAllRecipes().first()
            val inventory = inventoryRepository.getAllItems().first()
            val allMeals = weeklyPlan.meals.values.flatten()

            val shoppingList = mealPlanGenerator.getShoppingList(allMeals, recipes, inventory)
            _uiState.update { it.copy(shoppingList = shoppingList, showShoppingList = true) }
        }
    }

    fun dismissShoppingList() {
        _uiState.update { it.copy(showShoppingList = false) }
    }
}
