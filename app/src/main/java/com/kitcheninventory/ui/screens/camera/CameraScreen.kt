package com.kitcheninventory.ui.screens.camera

import android.Manifest
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.kitcheninventory.domain.model.*
import com.kitcheninventory.service.RecognizedFood
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onNavigateBack: () -> Unit,
    viewModel: CameraViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Create a temporary file for the camera photo
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            viewModel.onImageCaptured(context, photoUri!!)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.onImageCaptured(context, it) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            photoUri = createImageUri(context)
            photoUri?.let { cameraLauncher.launch(it) }
        } else {
            Toast.makeText(context, "Camera permission is required", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (uiState.cameraMode == CameraMode.ADD_TO_INVENTORY)
                            "Add Items" else "Remove Items"
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetState()
                        onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    onClick = { viewModel.setCameraMode(CameraMode.ADD_TO_INVENTORY) },
                    label = { Text("Add to Inventory") },
                    selected = uiState.cameraMode == CameraMode.ADD_TO_INVENTORY,
                    leadingIcon = {
                        if (uiState.cameraMode == CameraMode.ADD_TO_INVENTORY)
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    onClick = { viewModel.setCameraMode(CameraMode.REMOVE_FROM_INVENTORY) },
                    label = { Text("Remove / Waste") },
                    selected = uiState.cameraMode == CameraMode.REMOVE_FROM_INVENTORY,
                    leadingIcon = {
                        if (uiState.cameraMode == CameraMode.REMOVE_FROM_INVENTORY)
                            Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Storage location selector (only for add mode)
            if (uiState.cameraMode == CameraMode.ADD_TO_INVENTORY) {
                Text(
                    "Where are these items stored?",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StorageLocation.entries.take(4).forEach { location ->
                        FilterChip(
                            onClick = { viewModel.setStorageLocation(location) },
                            label = { Text(location.displayName) },
                            selected = uiState.selectedLocation == location
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Image preview or capture prompt
            if (uiState.capturedImageUri != null) {
                AsyncImage(
                    model = uiState.capturedImageUri,
                    contentDescription = "Captured photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Camera/Gallery buttons
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.CameraAlt,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Take a photo of your food items")
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }) {
                                Icon(Icons.Default.CameraAlt, null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Camera")
                            }
                            OutlinedButton(onClick = {
                                galleryLauncher.launch("image/*")
                            }) {
                                Icon(Icons.Default.PhotoLibrary, null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gallery")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Processing indicator
            if (uiState.isProcessing) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Analyzing image...")
            }

            // Error message
            uiState.error?.let { error ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(error, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            // Recognized items
            if (uiState.recognizedItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Recognized Items",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(uiState.recognizedItems) { food ->
                        RecognizedFoodItem(
                            food = food,
                            isSelected = food.name in uiState.selectedItems,
                            onToggle = { viewModel.toggleItemSelection(food.name) }
                        )
                    }
                }

                // Manual add
                var manualName by remember { mutableStateOf("") }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = manualName,
                        onValueChange = { manualName = it },
                        placeholder = { Text("Add item manually") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (manualName.isNotBlank()) {
                                viewModel.addManualItem(manualName)
                                manualName = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.AddCircle, "Add")
                    }
                }

                // Save button
                Button(
                    onClick = {
                        if (uiState.cameraMode == CameraMode.ADD_TO_INVENTORY) {
                            viewModel.saveToInventory()
                        } else {
                            viewModel.removeFromInventory(WasteReason.OTHER)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.selectedItems.isNotEmpty()
                ) {
                    Icon(
                        if (uiState.cameraMode == CameraMode.ADD_TO_INVENTORY)
                            Icons.Default.Save else Icons.Default.Delete,
                        null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (uiState.cameraMode == CameraMode.ADD_TO_INVENTORY)
                            "Add ${uiState.selectedItems.size} items to inventory"
                        else "Log ${uiState.selectedItems.size} items as waste"
                    )
                }
            }

            // Success message
            if (uiState.itemsSaved) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Items saved successfully!")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { viewModel.resetState() }) {
                        Text("Scan More")
                    }
                    Button(onClick = {
                        viewModel.resetState()
                        onNavigateBack()
                    }) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
fun RecognizedFoodItem(
    food: RecognizedFood,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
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
                checked = isSelected,
                onCheckedChange = { onToggle() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = food.suggestedCategory.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${(food.confidence * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun createImageUri(context: Context): Uri {
    val imageFile = File(context.cacheDir, "camera_photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile
    )
}
