package com.example.agrismart.screens.crops

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.agrismart.data.CropViewModel
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropDetailScreen(
    navController: NavHostController,
    cropId: String
) {
    val viewModel: CropViewModel = viewModel()
    val crop by viewModel.getCropById(cropId).collectAsState(initial = null)

    if (crop == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val c = crop!!

    // 🌱 TIME
    val now = System.currentTimeMillis()
    val planting = c.plantingDate.toLongOrNull() ?: now
    val days = (now - planting) / (1000 * 60 * 60 * 24)

    // 🌦 FACTORS
    val tempFactor = when {
        c.temp in 20.0..30.0 -> 1f
        c.temp > 35 -> 0.7f
        else -> 0.85f
    }

    val humidityFactor = when {
        c.humidity in 50..80 -> 1f
        c.humidity > 85 -> 0.75f
        else -> 0.9f
    }

    val moistureFactor = when {
        c.soilMoisture < 30 -> 0.6f
        c.soilMoisture < 50 -> 0.85f
        else -> 1f
    }

    // 🌱 GROWTH
    val growthProgress = min(
        (days / 90f) * tempFactor * humidityFactor * moistureFactor,
        1f
    )

    val stage = viewModel.cropStage(
        when {
            growthProgress < 0.3 -> 0
            growthProgress < 0.6 -> 1
            growthProgress < 0.9 -> 2
            else -> 3
        }
    )

    // 🌾 YIELD MODEL
    val yieldFactor = when {
        c.name.contains("maize", true) -> 120f
        c.name.contains("wheat", true) -> 90f
        c.name.contains("tomato", true) -> 70f
        else -> 60f
    }

    val farmSize = c.farmSize ?: 1f
    val estimatedYield = (growthProgress * farmSize * yieldFactor).toInt()
    val actualYield = c.lastYield ?: 0f

    val efficiency =
        if (estimatedYield > 0) ((actualYield / estimatedYield) * 100).toInt()
        else 0

    // 🤖 AI PREDICTIONS
    val diseaseProbability = when {
        c.humidity > 85 && c.temp > 28 -> 0.8f
        c.humidity > 70 -> 0.5f
        else -> 0.2f
    }

    val daysRemaining = ((1f - growthProgress) * 90).toInt()

    // ⚠️ ALERT
    val alert = when {
        c.soilMoisture < 30 -> "⚠️ Soil too dry"
        diseaseProbability > 0.7 -> "🐛 High disease risk"
        growthProgress < 0.4 && days > 25 -> "🌿 Slow growth detected"
        else -> ""
    }

    // 🧾 INPUT
    var showDialog by remember { mutableStateOf(false) }
    var farmInput by remember { mutableStateOf("") }
    var yieldInput by remember { mutableStateOf("") }
    var tempInput by remember { mutableStateOf("") }
    var moistureInput by remember { mutableStateOf("") }
    var humidityInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(c.name) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0D1B1E))
                .padding(padding)
                .padding(16.dp)
        ) {

            item {
                AsyncImage(
                    model = c.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.height(160.dp).fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                Text(c.name, color = Color.White)
                Text("Stage: $stage", color = Color.Green)
            }

            if (alert.isNotEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(Color(0xFFFFA726))) {
                        Row(Modifier.padding(12.dp)) {
                            Icon(Icons.Default.Warning, null)
                            Spacer(Modifier.width(10.dp))
                            Text(alert)
                        }
                    }
                }
            }

            item {
                CardSection("📊 Smart Analytics") {
                    Text("Growth: ${(growthProgress * 100).toInt()}%", color = Color.White)
                    Text("Days: $days", color = Color.Gray)
                    Text("Harvest in: $daysRemaining days", color = Color.Green)

                    Spacer(Modifier.height(6.dp))

                    Text("Efficiency: $efficiency%", color = if (efficiency > 70) Color.Green else Color.Red)
                    Text("Disease Risk: ${(diseaseProbability * 100).toInt()}%", color = Color.Yellow)

                    Spacer(Modifier.height(6.dp))

                    Text(viewModel.irrigationAdvice(c), color = Color.Cyan)
                }
            }

            item {
                CardSection("🌾 Yield System") {
                    Text("Farm Size: $farmSize ha", color = Color.White)
                    Text("Predicted Yield: $estimatedYield kg", color = Color.Green)
                    Text("Actual Yield: ${actualYield.toInt()} kg", color = Color.White)
                }
            }

            item {
                CardSection("🌡 Live Farm Data") {
                    Text("Temp: ${c.temp}°C", color = Color.Gray)
                    Text("Soil Moisture: ${c.soilMoisture}%", color = Color.Gray)
                    Text("Humidity: ${c.humidity}%", color = Color.Gray)
                }
            }

            item {
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { showDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("⚙️ Update Farm Data")
                }
            }
        }
    }

    // ✅ REAL DATA UPDATE
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                Button(onClick = {

                    viewModel.updateFullCropData(
                        cropId = cropId,
                        farmSize = farmInput.toFloatOrNull() ?: farmSize,
                        yield = yieldInput.toFloatOrNull() ?: actualYield,
                        temp = tempInput.toDoubleOrNull() ?: c.temp,
                        moisture = moistureInput.toIntOrNull() ?: c.soilMoisture,
                        humidity = humidityInput.toIntOrNull() ?: c.humidity
                    )

                    showDialog = false
                }) {
                    Text("Save")
                }
            },
            title = { Text("Update Farm Data") },
            text = {
                Column {
                    OutlinedTextField(farmInput, { farmInput = it }, label = { Text("Farm Size") })
                    OutlinedTextField(yieldInput, { yieldInput = it }, label = { Text("Yield") })
                    OutlinedTextField(tempInput, { tempInput = it }, label = { Text("Temperature") })
                    OutlinedTextField(moistureInput, { moistureInput = it }, label = { Text("Soil Moisture") })
                    OutlinedTextField(humidityInput, { humidityInput = it }, label = { Text("Humidity") })
                }
            }
        )
    }
}

// UI
@Composable
fun CardSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(Color.White.copy(alpha = 0.05f))
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color.Gray)
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}
@Preview(showBackground = true)
@Composable
fun CropDetailpreview(){
    CropDetailScreen(rememberNavController(), "dummy_id")
}
