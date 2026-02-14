package com.kitcheninventory.ui.screens.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.service.RecipeSuggestion
import com.kitcheninventory.ui.components.EmptyStateMessage
import com.kitcheninventory.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    viewModel: RecipesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recipes") },
                actions = {
                    IconButton(onClick = { viewModel.toggleShowMakeable() }) {
                        Icon(
                            imageVector = if (uiState.showOnlyMakeable) Icons.Default.CheckCircle
                            else Icons.Default.CheckCircleOutline,
                            contentDescription = "Show makeable only"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddRecipeDialog() }) {
                Icon(Icons.Default.Add, "Add recipe")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search recipes or ingredients...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search") },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, "Clear")
                        }
                    }
                },
                singleLine = true
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    // Expiring items suggestions
                    if (uiState.expiringSuggestions.isNotEmpty()) {
                        item {
                            Text(
                                "Use Expiring Items",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                color = WarningOrange
                            )
                        }
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(uiState.expiringSuggestions.take(5)) { suggestion ->
                                    SuggestionCard(
                                        suggestion = suggestion,
                                        onClick = { viewModel.selectRecipe(suggestion.recipe) },
                                        modifier = Modifier.width(200.dp)
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }

                    // Top suggestions
                    if (uiState.suggestions.any { it.canMake }) {
                        item {
                            Text(
                                "Ready to Make",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(uiState.suggestions.filter { it.canMake }) { suggestion ->
                                    SuggestionCard(
                                        suggestion = suggestion,
                                        onClick = { viewModel.selectRecipe(suggestion.recipe) },
                                        modifier = Modifier.width(200.dp)
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }

                    // All recipes
                    item {
                        Text(
                            "All Recipes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }

                    if (uiState.filteredRecipes.isEmpty()) {
                        item {
                            EmptyStateMessage(
                                icon = {
                                    Icon(
                                        Icons.Default.MenuBook,
                                        null,
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                title = "No recipes found",
                                subtitle = "Add recipes or adjust your filters"
                            )
                        }
                    }

                    items(uiState.filteredRecipes, key = { it.id }) { recipe ->
                        val suggestion = viewModel.getSuggestionForRecipe(recipe)
                        RecipeListItem(
                            recipe = recipe,
                            matchPercentage = suggestion?.matchPercentage ?: 0,
                            canMake = suggestion?.canMake ?: false,
                            onClick = { viewModel.selectRecipe(recipe) },
                            onFavorite = { viewModel.toggleFavorite(recipe) }
                        )
                    }
                }
            }
        }
    }

    // Recipe detail dialog
    if (uiState.showRecipeDetail && uiState.selectedRecipe != null) {
        RecipeDetailDialog(
            recipe = uiState.selectedRecipe!!,
            suggestion = viewModel.getSuggestionForRecipe(uiState.selectedRecipe!!),
            onDismiss = { viewModel.dismissRecipeDetail() },
            onFavorite = { viewModel.toggleFavorite(uiState.selectedRecipe!!) },
            onDelete = {
                viewModel.deleteRecipe(uiState.selectedRecipe!!)
                viewModel.dismissRecipeDetail()
            }
        )
    }

    // Add recipe dialog
    if (uiState.showAddRecipeDialog) {
        AddRecipeDialog(
            onDismiss = { viewModel.dismissAddRecipeDialog() },
            onSave = { viewModel.addRecipe(it) }
        )
    }
}

@Composable
fun SuggestionCard(
    suggestion: RecipeSuggestion,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = suggestion.recipe.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${suggestion.matchPercentage}% match",
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    suggestion.matchPercentage >= 80 -> SuccessGreen
                    suggestion.matchPercentage >= 50 -> WarningOrange
                    else -> ErrorRed
                }
            )
            if (suggestion.canMake) {
                Text(
                    text = "Ready to cook!",
                    style = MaterialTheme.typography.bodySmall,
                    color = SuccessGreen,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "Missing: ${suggestion.missingIngredients.size} items",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (suggestion.usesExpiringItems) {
                Text(
                    text = "Uses expiring items!",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarningOrange,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${suggestion.recipe.totalTimeMinutes} min | ${suggestion.recipe.cuisineType}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RecipeListItem(
    recipe: Recipe,
    matchPercentage: Int,
    canMake: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${recipe.totalTimeMinutes} min | ${recipe.servings} servings | ${recipe.cuisineType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    recipe.dietTags.take(3).forEach { tag ->
                        SuggestionChip(
                            onClick = {},
                            label = {
                                Text(
                                    tag.displayName,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$matchPercentage%",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        canMake -> SuccessGreen
                        matchPercentage >= 50 -> WarningOrange
                        else -> ErrorRed
                    }
                )
                Text(
                    text = "match",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onFavorite) {
                Icon(
                    imageVector = if (recipe.isFavorite) Icons.Default.Favorite
                    else Icons.Default.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (recipe.isFavorite) ErrorRed else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun RecipeDetailDialog(
    recipe: Recipe,
    suggestion: RecipeSuggestion?,
    onDismiss: () -> Unit,
    onFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(recipe.name, modifier = Modifier.weight(1f))
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (recipe.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        "Favorite",
                        tint = if (recipe.isFavorite) ErrorRed else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(recipe.description, style = MaterialTheme.typography.bodyMedium)

                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text("Prep", style = MaterialTheme.typography.labelSmall)
                        Text("${recipe.prepTimeMinutes} min", fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Cook", style = MaterialTheme.typography.labelSmall)
                        Text("${recipe.cookTimeMinutes} min", fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Servings", style = MaterialTheme.typography.labelSmall)
                        Text("${recipe.servings}", fontWeight = FontWeight.Bold)
                    }
                    if (recipe.calories > 0) {
                        Column {
                            Text("Calories", style = MaterialTheme.typography.labelSmall)
                            Text("${recipe.calories}", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (suggestion != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (suggestion.canMake)
                                SuccessGreen.copy(alpha = 0.1f) else WarningOrange.copy(alpha = 0.1f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                if (suggestion.canMake) "You have all ingredients!"
                                else "Missing ${suggestion.missingIngredients.size} ingredient(s)",
                                fontWeight = FontWeight.Bold,
                                color = if (suggestion.canMake) SuccessGreen else WarningOrange
                            )
                            suggestion.missingIngredients.forEach { ing ->
                                Text("- ${ing.quantity} ${ing.unit} ${ing.name}",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                Divider()
                Text("Ingredients", fontWeight = FontWeight.Bold)
                recipe.ingredients.forEach { ing ->
                    Text("- ${ing.quantity} ${ing.unit} ${ing.name}",
                        style = MaterialTheme.typography.bodyMedium)
                }

                Divider()
                Text("Instructions", fontWeight = FontWeight.Bold)
                Text(recipe.instructions, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = {
            TextButton(onClick = onDelete) {
                Text("Delete", color = ErrorRed)
            }
        }
    )
}

@Composable
fun AddRecipeDialog(
    onDismiss: () -> Unit,
    onSave: (Recipe) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }
    var ingredientsText by remember { mutableStateOf("") }
    var servings by remember { mutableStateOf("4") }
    var prepTime by remember { mutableStateOf("10") }
    var cookTime by remember { mutableStateOf("20") }
    var cuisine by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Recipe") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Recipe Name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
                OutlinedTextField(
                    value = description, onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(), maxLines = 2
                )
                OutlinedTextField(
                    value = ingredientsText, onValueChange = { ingredientsText = it },
                    label = { Text("Ingredients (one per line)") },
                    modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 6,
                    placeholder = { Text("e.g., 2 cups flour\n1 lb chicken\n3 cloves garlic") }
                )
                OutlinedTextField(
                    value = instructions, onValueChange = { instructions = it },
                    label = { Text("Instructions") },
                    modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 6
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = servings, onValueChange = { servings = it },
                        label = { Text("Servings") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = prepTime, onValueChange = { prepTime = it },
                        label = { Text("Prep (min)") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = cookTime, onValueChange = { cookTime = it },
                        label = { Text("Cook (min)") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
                OutlinedTextField(
                    value = cuisine, onValueChange = { cuisine = it },
                    label = { Text("Cuisine Type") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val ingredients = ingredientsText.lines()
                        .filter { it.isNotBlank() }
                        .map { line ->
                            val parts = line.trim().split(" ", limit = 3)
                            RecipeIngredient(
                                name = parts.getOrElse(2) { parts.lastOrNull() ?: line },
                                quantity = parts.firstOrNull()?.toDoubleOrNull() ?: 1.0,
                                unit = parts.getOrElse(1) { "pcs" }
                            )
                        }
                    onSave(
                        Recipe(
                            name = name,
                            description = description,
                            instructions = instructions,
                            ingredients = ingredients,
                            servings = servings.toIntOrNull() ?: 4,
                            prepTimeMinutes = prepTime.toIntOrNull() ?: 10,
                            cookTimeMinutes = cookTime.toIntOrNull() ?: 20,
                            cuisineType = cuisine
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
