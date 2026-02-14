package com.kitcheninventory.ui.screens.foodwaste

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.ui.components.EmptyStateMessage
import com.kitcheninventory.ui.components.StatCard
import com.kitcheninventory.ui.theme.*
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodWasteScreen(
    onNavigateToCamera: () -> Unit,
    viewModel: FoodWasteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Food Waste Tracker") },
                actions = {
                    IconButton(onClick = { viewModel.toggleStatsView() }) {
                        Icon(
                            if (uiState.showStatsView) Icons.Default.List else Icons.Default.BarChart,
                            "Toggle view"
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
                    Icon(Icons.Default.CameraAlt, "Scan waste")
                }
                Spacer(modifier = Modifier.height(12.dp))
                FloatingActionButton(onClick = { viewModel.showAddWasteDialog() }) {
                    Icon(Icons.Default.Add, "Log waste")
                }
            }
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (uiState.showStatsView) {
            // Stats view
            WasteStatsView(
                stats = uiState.wasteStats,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            // List view
            if (uiState.wasteItems.isEmpty()) {
                EmptyStateMessage(
                    icon = {
                        Icon(
                            Icons.Default.DeleteSweep,
                            null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = "No food waste logged",
                    subtitle = "Start tracking waste to get insights and reduce it",
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    // Summary card at top
                    uiState.wasteStats?.let { stats ->
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = ErrorRed.copy(alpha = 0.1f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "${stats.totalItemsWasted}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ErrorRed
                                        )
                                        Text("Items Wasted", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            "$${String.format("%.2f", stats.totalEstimatedCost)}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ErrorRed
                                        )
                                        Text("Total Cost", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }

                    items(uiState.wasteItems, key = { it.id }) { waste ->
                        WasteItemCard(
                            waste = waste,
                            onDelete = { viewModel.deleteWaste(waste) }
                        )
                    }
                }
            }
        }
    }

    // Add waste dialog
    if (uiState.showAddWasteDialog) {
        AddWasteDialog(
            onDismiss = { viewModel.dismissAddWasteDialog() },
            onSave = { viewModel.addWaste(it) }
        )
    }
}

@Composable
fun WasteItemCard(
    waste: FoodWaste,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.DeleteSweep,
                null,
                tint = ErrorRed.copy(alpha = 0.7f),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = waste.itemName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${waste.quantity} ${waste.unit.abbreviation} | ${waste.reason.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = waste.dateWasted.format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (waste.estimatedCost > 0) {
                Text(
                    text = "$${String.format("%.2f", waste.estimatedCost)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = ErrorRed
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, "Delete", modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun WasteStatsView(
    stats: WasteStats?,
    modifier: Modifier = Modifier
) {
    if (stats == null) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No data available yet")
        }
        return
    }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stats cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Items Wasted",
                value = "${stats.totalItemsWasted}",
                icon = { Icon(Icons.Default.DeleteSweep, null, tint = ErrorRed) },
                color = ErrorRed,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Total Cost",
                value = "$${String.format("%.2f", stats.totalEstimatedCost)}",
                icon = { Icon(Icons.Default.AttachMoney, null, tint = WarningOrange) },
                color = WarningOrange,
                modifier = Modifier.weight(1f)
            )
        }

        // Most wasted category
        stats.mostWastedCategory?.let { category ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Most Wasted Category", fontWeight = FontWeight.Bold)
                    Text(
                        category.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = ErrorRed
                    )
                }
            }
        }

        // Most common reason
        stats.mostCommonReason?.let { reason ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Most Common Reason", fontWeight = FontWeight.Bold)
                    Text(
                        reason.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = WarningOrange
                    )
                }
            }
        }

        // Waste by category
        if (stats.wasteByCategory.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Waste by Category", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    stats.wasteByCategory.entries.sortedByDescending { it.value }.forEach { (cat, count) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(cat.displayName, style = MaterialTheme.typography.bodyMedium)
                            Text("$count items", fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = {
                                count.toFloat() / (stats.totalItemsWasted.coerceAtLeast(1)).toFloat()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            color = ErrorRed,
                        )
                    }
                }
            }
        }

        // Recommendations
        if (stats.recommendations.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = SuccessGreen.copy(alpha = 0.1f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, null, tint = SuccessGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Recommendations", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    stats.recommendations.forEach { recommendation ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text("- ", fontWeight = FontWeight.Bold, color = SuccessGreen)
                            Text(recommendation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWasteDialog(
    onDismiss: () -> Unit,
    onSave: (FoodWaste) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(FoodCategory.OTHER) }
    var quantity by remember { mutableStateOf("1") }
    var unit by remember { mutableStateOf(MeasureUnit.PIECES) }
    var reason by remember { mutableStateOf(WasteReason.EXPIRED) }
    var cost by remember { mutableStateOf("") }

    var categoryExpanded by remember { mutableStateOf(false) }
    var reasonExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Food Waste") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Item Name") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )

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

                ExposedDropdownMenuBox(
                    expanded = reasonExpanded,
                    onExpandedChange = { reasonExpanded = it }
                ) {
                    OutlinedTextField(
                        value = reason.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Reason") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reasonExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = reasonExpanded,
                        onDismissRequest = { reasonExpanded = false }
                    ) {
                        WasteReason.entries.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r.displayName) },
                                onClick = { reason = r; reasonExpanded = false }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = quantity, onValueChange = { quantity = it },
                        label = { Text("Qty") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                    OutlinedTextField(
                        value = cost, onValueChange = { cost = it },
                        label = { Text("Est. Cost ($)") },
                        modifier = Modifier.weight(1f), singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        FoodWaste(
                            itemName = name,
                            category = category,
                            quantity = quantity.toDoubleOrNull() ?: 1.0,
                            unit = unit,
                            reason = reason,
                            estimatedCost = cost.toDoubleOrNull() ?: 0.0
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
