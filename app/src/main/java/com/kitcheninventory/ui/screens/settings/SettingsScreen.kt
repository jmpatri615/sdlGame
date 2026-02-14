package com.kitcheninventory.ui.screens.settings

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.ui.components.EmptyStateMessage
import com.kitcheninventory.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Diet & Settings") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddDietDialog() }) {
                Icon(Icons.Default.Add, "Add diet")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Diet Preferences",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Active diets will filter recipe suggestions and meal plans.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.dietPreferences.isEmpty()) {
                item {
                    EmptyStateMessage(
                        icon = {
                            Icon(
                                Icons.Default.FoodBank,
                                null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        title = "No diet preferences set",
                        subtitle = "Add your dietary preferences to get tailored recipes"
                    )
                }
            }

            items(uiState.dietPreferences, key = { it.id }) { preference ->
                DietPreferenceCard(
                    preference = preference,
                    onToggle = { viewModel.toggleActive(preference) },
                    onEdit = { viewModel.showEditDietDialog(preference) },
                    onDelete = { viewModel.deletePreference(preference) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "About Kitchen Inventory",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Track your kitchen inventory with photo recognition. " +
                        "Get recipe suggestions based on what you have. " +
                        "Plan meals, track food waste, and reduce waste with smart recommendations.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Version 1.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // Add/Edit dialog
    if (uiState.showAddDietDialog) {
        AddEditDietDialog(
            editing = uiState.editingPreference,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { pref ->
                if (uiState.editingPreference != null) {
                    viewModel.updateDietPreference(pref)
                } else {
                    viewModel.addDietPreference(pref)
                }
            }
        )
    }
}

@Composable
fun DietPreferenceCard(
    preference: DietPreference,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (preference.isActive)
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = preference.isActive,
                onCheckedChange = { onToggle() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preference.dietType.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                if (preference.allergies.isNotEmpty()) {
                    Text(
                        text = "Allergies: ${preference.allergies.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed
                    )
                }
                if (preference.calorieTarget > 0) {
                    Text(
                        text = "Calorie target: ${preference.calorieTarget} cal/day",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (preference.notes.isNotBlank()) {
                    Text(
                        text = preference.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, "Edit", modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDietDialog(
    editing: DietPreference?,
    onDismiss: () -> Unit,
    onSave: (DietPreference) -> Unit
) {
    var selectedDiet by remember { mutableStateOf(editing?.dietType ?: DietType.NONE) }
    var allergies by remember { mutableStateOf(editing?.allergies?.joinToString(", ") ?: "") }
    var calorieTarget by remember { mutableStateOf(editing?.calorieTarget?.toString() ?: "") }
    var notes by remember { mutableStateOf(editing?.notes ?: "") }
    var dietExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editing != null) "Edit Diet Preference" else "Add Diet Preference") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = dietExpanded,
                    onExpandedChange = { dietExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedDiet.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Diet Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dietExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dietExpanded,
                        onDismissRequest = { dietExpanded = false }
                    ) {
                        DietType.entries.forEach { diet ->
                            DropdownMenuItem(
                                text = { Text(diet.displayName) },
                                onClick = { selectedDiet = diet; dietExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Allergies (comma-separated)") },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g., peanuts, shellfish, gluten") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = calorieTarget,
                    onValueChange = { calorieTarget = it },
                    label = { Text("Daily Calorie Target (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val allergyList = if (allergies.isBlank()) emptyList()
                    else allergies.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    onSave(
                        DietPreference(
                            id = editing?.id ?: 0,
                            dietType = selectedDiet,
                            isActive = editing?.isActive ?: true,
                            allergies = allergyList,
                            calorieTarget = calorieTarget.toIntOrNull() ?: 0,
                            notes = notes
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
