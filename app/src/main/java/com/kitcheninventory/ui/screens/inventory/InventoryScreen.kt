package com.kitcheninventory.ui.screens.inventory

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.ui.components.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onNavigateToCamera: () -> Unit,
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Inventory (${uiState.itemCount})") },
                actions = {
                    IconButton(onClick = { viewModel.toggleExpiringSoon() }) {
                        Icon(
                            imageVector = if (uiState.showExpiringSoon) Icons.Default.NotificationsActive
                            else Icons.Default.Notifications,
                            contentDescription = "Expiring soon"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            Column {
                SmallFloatingActionButton(
                    onClick = onNavigateToCamera,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Icon(Icons.Default.CameraAlt, "Scan items")
                }
                Spacer(modifier = Modifier.height(12.dp))
                FloatingActionButton(onClick = { viewModel.showAddDialog() }) {
                    Icon(Icons.Default.Add, "Add item")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Search bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search inventory...") },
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

            // Location filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = { viewModel.onLocationFilter(null) },
                    label = { Text("All") },
                    selected = uiState.selectedLocation == null
                )
                StorageLocation.entries.forEach { location ->
                    FilterChip(
                        onClick = { viewModel.onLocationFilter(location) },
                        label = { Text(location.displayName) },
                        selected = uiState.selectedLocation == location,
                        leadingIcon = {
                            if (uiState.selectedLocation == location) {
                                Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.filteredItems.isEmpty()) {
                EmptyStateMessage(
                    icon = {
                        Icon(
                            Icons.Default.Kitchen,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = if (uiState.items.isEmpty()) "Your inventory is empty"
                    else "No items match your filters",
                    subtitle = if (uiState.items.isEmpty()) "Take a photo or add items manually to get started"
                    else "Try adjusting your search or filters",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(uiState.filteredItems, key = { it.id }) { item ->
                        InventoryItemCard(
                            item = item,
                            onEdit = { viewModel.showEditDialog(item) },
                            onDelete = { viewModel.deleteItem(item) },
                            onQuantityChange = { viewModel.updateQuantity(item, it) }
                        )
                    }
                }
            }
        }
    }

    // Add/Edit dialog
    if (uiState.showAddDialog) {
        AddEditItemDialog(
            editingItem = uiState.editingItem,
            onDismiss = { viewModel.dismissDialog() },
            onSave = { name, category, quantity, unit, location, expDate, notes ->
                if (uiState.editingItem != null) {
                    viewModel.updateItem(
                        uiState.editingItem!!.copy(
                            name = name,
                            category = category,
                            quantity = quantity,
                            unit = unit,
                            location = location,
                            expirationDate = expDate,
                            notes = notes
                        )
                    )
                } else {
                    viewModel.addItem(name, category, quantity, unit, location, expDate, notes, null)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditItemDialog(
    editingItem: InventoryItem?,
    onDismiss: () -> Unit,
    onSave: (String, FoodCategory, Double, MeasureUnit, StorageLocation, LocalDate?, String) -> Unit
) {
    var name by remember { mutableStateOf(editingItem?.name ?: "") }
    var category by remember { mutableStateOf(editingItem?.category ?: FoodCategory.OTHER) }
    var quantity by remember { mutableStateOf(editingItem?.quantity?.toString() ?: "1") }
    var unit by remember { mutableStateOf(editingItem?.unit ?: MeasureUnit.PIECES) }
    var location by remember { mutableStateOf(editingItem?.location ?: StorageLocation.FRIDGE) }
    var notes by remember { mutableStateOf(editingItem?.notes ?: "") }

    var categoryExpanded by remember { mutableStateOf(false) }
    var unitExpanded by remember { mutableStateOf(false) }
    var locationExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editingItem != null) "Edit Item" else "Add Item") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Category dropdown
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        FoodCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = { category = cat; categoryExpanded = false }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quantity,
                        onValueChange = { quantity = it },
                        label = { Text("Qty") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    ExposedDropdownMenuBox(
                        expanded = unitExpanded,
                        onExpandedChange = { unitExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = unit.abbreviation,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                            modifier = Modifier.menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = unitExpanded,
                            onDismissRequest = { unitExpanded = false }
                        ) {
                            MeasureUnit.entries.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text("${u.displayName} (${u.abbreviation})") },
                                    onClick = { unit = u; unitExpanded = false }
                                )
                            }
                        }
                    }
                }

                // Location dropdown
                ExposedDropdownMenuBox(
                    expanded = locationExpanded,
                    onExpandedChange = { locationExpanded = it }
                ) {
                    OutlinedTextField(
                        value = location.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Storage Location") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locationExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = locationExpanded,
                        onDismissRequest = { locationExpanded = false }
                    ) {
                        StorageLocation.entries.forEach { loc ->
                            DropdownMenuItem(
                                text = { Text(loc.displayName) },
                                onClick = { location = loc; locationExpanded = false }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val qty = quantity.toDoubleOrNull() ?: 1.0
                    onSave(name, category, qty, unit, location, null, notes)
                },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
