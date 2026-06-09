package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch
import com.google.accompanist.permissions.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: CalorieViewModel = viewModel(factory = CalorieViewModel.Factory)
                CalorieScreen(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, com.google.accompanist.permissions.ExperimentalPermissionsApi::class)
@Composable
fun CalorieScreen(viewModel: CalorieViewModel) {
    val logs by viewModel.logs.collectAsState()
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    var foodName by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            scope.launch {
                val result = viewModel.analyzeFood(bitmap)
                // Parse result and fill fields
                val parts = result.split(",")
                if (parts.size >= 2) {
                    foodName = parts[0].trim()
                    calories = parts[1].replace(Regex("[^0-9]"), "").trim()
                }
            }
        }
    }

    val cameraPermissionState = com.google.accompanist.permissions.rememberPermissionState(
        permission = android.Manifest.permission.CAMERA
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showBottomSheet = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Entry") }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp)) {
            Text("Dashboard", style = MaterialTheme.typography.headlineMedium)
            
            Text("Recent Logs", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(vertical = 8.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(logs, key = { it.id }) { log ->
                    AnimatedVisibility(visible = true, enter = fadeIn() + expandVertically()) {
                        Card(modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()) {
                            Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(log.foodName)
                                Text("${log.calories} kcal")
                            }
                        }
                    }
                }
            }
        }
        
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Add Food", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(
                        value = foodName,
                        onValueChange = { foodName = it },
                        label = { Text("Food Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (foodName.isNotEmpty() && calories.isNotEmpty()) {
                                viewModel.addLog(calories.toIntOrNull() ?: 0, foodName)
                                foodName = ""
                                calories = ""
                                showBottomSheet = false
                            }
                        },
                        modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth()
                    ) {
                        Text("Save")
                    }
                    Button(
                        onClick = {
                            if (cameraPermissionState.status.isGranted) {
                                cameraLauncher.launch(null)
                            } else {
                                cameraPermissionState.launchPermissionRequest()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Scan Food")
                    }
                }
            }
        }
    }
}
