package com.example.agrismart.screens.camera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.agrismart.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.*
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class AiCropAssistantActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                CameraScreen(
                    navController = rememberNavController()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(navController: NavController) {

    val context = LocalContext.current

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            hasPermission = it
        }

    LaunchedEffect(Unit) {

        if (!hasPermission) {

            permissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    var selectedBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }

    var aiResponse by remember {
        mutableStateOf(
            "Capture or upload a crop image."
        )
    }

    var loading by remember {
        mutableStateOf(value = false)
    }

    val galleryLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            uri?.let {

                try {

                    val stream =
                        context.contentResolver
                            .openInputStream(it)

                    val bitmap =
                        BitmapFactory.decodeStream(stream)

                    selectedBitmap = bitmap

                    analyzeImageWithGemini(
                        bitmap = bitmap,
                        onLoading = { isLoading ->
                            loading = isLoading
                        },
                        onResult = { result ->
                            aiResponse = result
                        }
                    )

                } catch (e: Exception) {

                    aiResponse =
                        "Image Error:\n${e.message}"
                }
            }
        }

    Scaffold(

        topBar = {

            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text("AgriSmart AI Scanner")
                }
            )
        }

    ) { padding ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(
                    rememberScrollState()
                )

        ) {

            if (hasPermission) {

                CameraPreview(

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp),

                    onPhotoCaptured = { bitmap ->

                        selectedBitmap = bitmap

                        analyzeImageWithGemini(
                            bitmap = bitmap,
                            onLoading = {
                                loading = it
                            },
                            onResult = {
                                aiResponse = it
                            }
                        )
                    }
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Row(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),

                horizontalArrangement =
                    Arrangement.Center

            ) {

                Button(

                    onClick = {
                        galleryLauncher.launch(
                            "image/*"
                        )
                    }

                ) {

                    Icon(
                        Icons.Default.Image,
                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text("Gallery")
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            selectedBitmap?.let {

                Image(

                    bitmap = it.asImageBitmap(),

                    contentDescription = null,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .padding(horizontal = 16.dp),

                    contentScale = ContentScale.Crop
                )
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Card(

                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                shape = RoundedCornerShape(20.dp)

            ) {

                Column(

                    modifier = Modifier
                        .padding(16.dp)

                ) {

                    Text(

                        text = "AI Diagnosis",

                        style =
                            MaterialTheme.typography
                                .titleLarge
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    if (loading) {

                        CircularProgressIndicator()

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            "Analyzing crop image..."
                        )

                    } else {

                        Text(aiResponse)
                    }
                }
            }
        }
    }
}

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onPhotoCaptured: (Bitmap) -> Unit
) {

    val context = LocalContext.current

    val lifecycleOwner =
        LocalLifecycleOwner.current

    val previewView =
        remember {
            PreviewView(context)
        }

    val imageCapture =
        remember {
            ImageCapture.Builder().build()
        }

    val executor: ExecutorService =
        remember {
            Executors.newSingleThreadExecutor()
        }

    LaunchedEffect(Unit) {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({

            val cameraProvider =
                cameraProviderFuture.get()

            val preview =
                Preview.Builder()
                    .build()
                    .also {

                        it.setSurfaceProvider(
                            previewView.surfaceProvider
                        )
                    }

            try {

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )

            } catch (e: Exception) {

                Log.e(
                    "CAMERA",
                    e.message ?: "Camera Error"
                )
            }

        }, ContextCompat.getMainExecutor(context))
    }

    Box(modifier = modifier) {

        AndroidView(

            factory = {
                previewView
            },

            modifier = Modifier.fillMaxSize()
        )

        FloatingActionButton(

            onClick = {

                val file = File(
                    context.cacheDir,
                    "crop_scan.jpg"
                )

                val outputOptions =
                    ImageCapture.OutputFileOptions
                        .Builder(file)
                        .build()

                imageCapture.takePicture(

                    outputOptions,

                    executor,

                    object :
                        ImageCapture.OnImageSavedCallback {

                        override fun onImageSaved(
                            outputFileResults:
                            ImageCapture.OutputFileResults
                        ) {

                            val bitmap =
                                BitmapFactory.decodeFile(
                                    file.absolutePath
                                )

                            CoroutineScope(
                                Dispatchers.Main
                            ).launch {

                                onPhotoCaptured(bitmap)
                            }
                        }

                        override fun onError(
                            exception:
                            ImageCaptureException
                        ) {

                            Log.e(
                                "CAMERA_ERROR",
                                exception.message ?: ""
                            )
                        }
                    }
                )
            },

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)

        ) {

            Icon(
                Icons.Default.Camera,
                contentDescription = null
            )
        }
    }
}

fun analyzeImageWithGemini(
    bitmap: Bitmap,
    onLoading: (Boolean) -> Unit,
    onResult: (String) -> Unit
) {

    onLoading(true)

    CoroutineScope(Dispatchers.IO).launch {

        try {

            val apiKey =
                BuildConfig.GEMINI_API_KEY

            if (apiKey.isBlank()) {

                withContext(Dispatchers.Main) {

                    onLoading(false)

                    onResult(
                        "Gemini API key missing."
                    )
                }

                return@launch
            }

            val resizedBitmap =
                Bitmap.createScaledBitmap(
                    bitmap,
                    512,
                    512,
                    true
                )

            // FIXED MODEL NAME
            val model =
                GenerativeModel(

                    modelName =
                        "gemini-2.5-flash",

                    apiKey = apiKey
                )

            val prompt = """

You are an agriculture AI expert.

Analyze this crop image.

Provide:

1. Crop Name
2. Plant Health
3. Disease or Pest
4. Severity
5. Treatment
6. Fertilizer Recommendation
7. Prevention Tips
8. Confidence Level

Keep the response short and practical.

            """.trimIndent()

            val response =
                model.generateContent(

                    content {

                        image(resizedBitmap)

                        text(prompt)
                    }
                )

            val result =
                response.text
                    ?: "No response generated."

            withContext(Dispatchers.Main) {

                onLoading(false)

                onResult(result)
            }

        } catch (e: Exception) {

            Log.e(
                "GEMINI_ERROR",
                e.stackTraceToString()
            )

            withContext(Dispatchers.Main) {

                onLoading(false)

                onResult(
                    """
Gemini Error:

${e.message}

IMPORTANT FIX:

Your previous model names were invalid.

This file now uses:

gemini-1.5-flash-001

Also make sure:

1. Gemini API enabled
2. Billing enabled
3. Internet ON
4. Valid API key
5. Dependency = 0.9.0
                    """.trimIndent()
                )
            }
        }
    }
}