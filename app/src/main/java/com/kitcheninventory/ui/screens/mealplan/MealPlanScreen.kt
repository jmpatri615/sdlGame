package com.kitcheninventory.ui.screens.mealplan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.ui.components.EmptyStateMessage
import com.kitcheninventory.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealPlanScreen(
    viewModel: MealPlanViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meal Plan") },
                actions = {
                    IconButton(onClick = { viewModel.generateShoppingList() }) {
                        Icon(Icons.Default.ShoppingCart, "Shopping List")
                    }
                    IconButton(onClick = { viewModel.autoGeneratePlan() }) {
                        Icon(Icons.Default.AutoAwesome, "Auto Generate")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Week navigator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.navigateWeek(false) }) {
                    Icon(Icons.Default.ChevronLeft, "Previous week")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Week of ${uiState.weekStartDate.format(dateFormatter)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${uiState.weekStartDate.format(dateFormatter)} - ${uiState.weekStartDate.plusDays(6).format(dateFormatter)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { viewModel.navigateWeek(true) }) {
                    Icon(Icons.Default.ChevronRight, "Next week")
                }
            }

            // Day tabs
            ScrollableTabRow(
                selectedTabIndex = (uiState.selectedDate.toEpochDay() - uiState.weekStartDate.toEpochDay()).toInt().coerceIn(0, 6)
            ) {
                (0..6).forEach { dayOffset ->
                    val date = uiState.weekStartDate.plusDays(dayOffset.toLong())
                    val isToday = date == LocalDate.now()
                    Tab(
                        selected = uiState.selectedDate == date,
                        onClick = { viewModel.selectDate(date) },
                        text = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    date.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Meals for selected day
            val mealsForDay = uiState.weeklyPlan?.meals?.get(uiState.selectedDate) ?: emptyList()

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealType.entries.forEach { mealType ->
                        val mealsOfType = mealsForDay.filter { it.mealType == mealType }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = mealType.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(
                                    onClick = { viewModel.showAddMealDialog(mealType) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Add, "Add meal", modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        if (mealsOfType.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Text(
                                        text = "No meal planned",
                                        modifier = Modifier.padding(12.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        items(mealsOfType, key = { it.id }) { meal ->
                            MealPlanCard(
                                meal = meal,
                                onToggleCompleted = { viewModel.toggleMealCompleted(meal) },
                                onDelete = { viewModel.deleteMeal(meal) }
                            )
                        }

                        item { Spacer(modifier = Modifier.height(4.dp)) }
                    }
                }
            }
        }
    }

    // Add meal dialog
    if (uiState.showAddMealDialog) {
        AddMealDialog(
            recipes = uiState.availableRecipes,
            mealType = uiState.selectedMealType,
            date = uiState.selectedDate,
            onDismiss = { viewModel.dismissAddMealDialog() },
            onSelect = { recipe -> viewModel.addMealToPlan(recipe, uiState.selectedDate, uiState.selectedMealType) }
        )
    }

    // Shopping list dialog
    if (uiState.showShoppingList) {
        ShoppingListDialog(
            items = uiState.shoppingList,
            onDismiss = { viewModel.dismissShoppingList() }
        )
    }
}

@Composable
fun MealPlanCard(
    meal: MealPlan,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (meal.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = meal.isCompleted,
                onCheckedChange = { onToggleCompleted() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meal.recipeName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (meal.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "${meal.servings} servings",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, "Remove", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun AddMealDialog(
    recipes: List<Recipe>,
    mealType: MealType,
    date: LocalDate,
    onDismiss: () -> Unit,
    onSelect: (Recipe) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add ${mealType.displayName} for ${date.format(DateTimeFormatter.ofPattern("MMM d"))}") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(recipes) { recipe ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(recipe) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(recipe.name, fontWeight = FontWeight.Medium)
                                Text(
                                    "${recipe.totalTimeMinutes} min | ${recipe.servings} servings",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Icon(Icons.Default.Add, "Add")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ShoppingListDialog(
    items: List<RecipeIngredient>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShoppingCart, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Shopping List")
            }
        },
        text = {
            if (items.isEmpty()) {
                Text("You have everything you need! No shopping required.")
            } else {
                LazyColumn {
                    items(items) { ingredient ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.CheckBoxOutlineBlank,
                                null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${ingredient.quantity} ${ingredient.unit} ${ingredient.name}")
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}
