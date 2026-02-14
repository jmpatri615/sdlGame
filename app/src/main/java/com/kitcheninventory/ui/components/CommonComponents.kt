package com.kitcheninventory.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> FilterChipRow(
    items: List<T>,
    selectedItem: T?,
    onItemSelected: (T?) -> Unit,
    labelProvider: (T) -> String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(
            onClick = { onItemSelected(null) },
            label = { Text("All") },
            selected = selectedItem == null
        )
        items.forEach { item ->
            FilterChip(
                onClick = { onItemSelected(if (selectedItem == item) null else item) },
                label = { Text(labelProvider(item)) },
                selected = selectedItem == item
            )
        }
    }
}

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onQuantityChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val expiryColor = when {
        item.isExpired -> ErrorRed
        item.isExpiringSoon -> WarningOrange
        else -> Color.Unspecified
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(item.category),
                    contentDescription = item.category.displayName,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Item info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.quantity} ${item.unit.abbreviation} - ${item.location.displayName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.expirationDate != null) {
                    val daysText = item.daysUntilExpiration?.let { days ->
                        when {
                            days < 0 -> "Expired ${-days} days ago"
                            days == 0L -> "Expires today"
                            days == 1L -> "Expires tomorrow"
                            else -> "Expires in $days days"
                        }
                    } ?: ""
                    Text(
                        text = daysText,
                        style = MaterialTheme.typography.bodySmall,
                        color = expiryColor,
                        fontWeight = if (item.isExpired || item.isExpiringSoon) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            // Quantity controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onQuantityChange(item.quantity - 1) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Remove, "Decrease", modifier = Modifier.size(16.dp))
                }
                Text(
                    text = "${item.quantity.toInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { onQuantityChange(item.quantity + 1) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Add, "Increase", modifier = Modifier.size(16.dp))
                }
            }

            // More options
            var showMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Default.MoreVert, "More options")
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = { showMenu = false; onEdit() },
                        leadingIcon = { Icon(Icons.Default.Edit, null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = { showMenu = false; onDelete() },
                        leadingIcon = { Icon(Icons.Default.Delete, null) }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateMessage(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        icon()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: @Composable () -> Unit,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun getCategoryIcon(category: FoodCategory) = when (category) {
    FoodCategory.PRODUCE -> Icons.Default.Eco
    FoodCategory.DAIRY -> Icons.Default.Egg
    FoodCategory.MEAT -> Icons.Default.Restaurant
    FoodCategory.SEAFOOD -> Icons.Default.SetMeal
    FoodCategory.GRAINS -> Icons.Default.BakeryDining
    FoodCategory.CANNED -> Icons.Default.Inventory2
    FoodCategory.FROZEN -> Icons.Default.AcUnit
    FoodCategory.CONDIMENTS -> Icons.Default.LocalDining
    FoodCategory.SPICES -> Icons.Default.Spa
    FoodCategory.SNACKS -> Icons.Default.Cookie
    FoodCategory.BEVERAGES -> Icons.Default.LocalCafe
    FoodCategory.BAKING -> Icons.Default.CakeSlice
    FoodCategory.OILS -> Icons.Default.WaterDrop
    FoodCategory.NUTS -> Icons.Default.Forest
    FoodCategory.LEGUMES -> Icons.Default.Grass
    FoodCategory.PASTA -> Icons.Default.DinnerDining
    FoodCategory.OTHER -> Icons.Default.Category
}
