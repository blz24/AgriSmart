package com.example.agrismart.screens.crops

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.agrismart.data.CropViewModel
import com.example.agrismart.screens.profile.ProfileScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CropsScreen(navController: NavHostController) {

    val context = LocalContext.current
    val viewModel: CropViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }

    // 📷 IMAGE PICKER
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        if (uri == null) {
            Toast.makeText(context, "No image selected", Toast.LENGTH_SHORT).show()
            return@rememberLauncherForActivityResult
        }

        viewModel.uploadImage(context, uri) { url ->
            if (url.isNotEmpty()) {
                imageUrl = url
                Toast.makeText(context, "Image uploaded ✅", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Upload failed ❌", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 🌱 ADD CROP DIALOG
    if (showAddDialog) {

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            confirmButton = {
                Button(
                    onClick = {

                        when {
                            name.isBlank() -> {
                                Toast.makeText(context, "Enter crop name", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            details.isBlank() -> {
                                Toast.makeText(context, "Enter details", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            imageUrl.isBlank() -> {
                                Toast.makeText(context, "Upload image first", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                        }

                        viewModel.addCrop(name, details, imageUrl)

                        Toast.makeText(context, "Crop added 🌱", Toast.LENGTH_SHORT).show()

                        // reset
                        name = ""
                        details = ""
                        imageUrl = ""
                        showAddDialog = false
                    },
                    enabled = !state.isUploading
                ) {
                    Text("Save Crop")
                }
            },
            title = { Text("Add New Crop 🌱") },
            text = {
                Column {

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Crop Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Details") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isUploading
                    ) {
                        Text("Pick Image 📷")
                    }

                    if (state.isUploading) {
                        Spacer(Modifier.height(10.dp))
                        CircularProgressIndicator()
                    }

                    if (imageUrl.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        AsyncImage(
                            model = imageUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .height(140.dp)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        )
    }

    // 🌿 MAIN UI
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Crops 🌱") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    Button(onClick = { showAddDialog = true }) {
                        Text("+ Add")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            Modifier
                .fillMaxSize()
                .background(Color(0xFF0F2027))
                .padding(padding)
                .padding(16.dp)
        ) {

            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.error != null -> {
                    Text(state.error!!, color = Color.Red)
                }

                state.crops.isEmpty() -> {
                    Text(
                        "No crops yet 🌱",
                        color = Color.White,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                else -> {
                    LazyColumn {

                        items(state.crops) { crop ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp)
                                    .clickable {
                                        navController.navigate("cropDetails/${crop.id}")
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White.copy(alpha = 0.08f)
                                ),
                                shape = RoundedCornerShape(20.dp)
                            ) {

                                Column(Modifier.padding(16.dp)) {

                                    AsyncImage(
                                        model = crop.imageUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .height(160.dp)
                                            .fillMaxWidth()
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        crop.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        crop.details,
                                        color = Color.LightGray,
                                        maxLines = 2
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    LinearProgressIndicator(
                                        progress = {
                                            when (crop.stage) {
                                                0 -> 0.2f
                                                1 -> 0.5f
                                                2 -> 0.8f
                                                3 -> 1f
                                                else -> 0f
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color.Green
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text("🌦 ${viewModel.pestRisk(crop)}", color = Color.White)
                                    Text("💧 ${viewModel.irrigationAdvice(crop)}", color = Color.Cyan)
                                    Text("🌱 ${viewModel.cropStage(crop.stage)}", color = Color(0xFF81C784))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun Croppreview(){
    CropsScreen(rememberNavController())
}