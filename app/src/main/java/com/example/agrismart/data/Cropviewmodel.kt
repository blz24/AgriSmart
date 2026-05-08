package com.example.agrismart.data

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrismart.data.cloudinary.CloudinaryUploader
import com.google.firebase.database.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// ---------------- UI STATE ----------------
data class CropUiState(
    val isLoading: Boolean = true,
    val isUploading: Boolean = false,
    val crops: List<Crop> = emptyList(),
    val error: String? = null
)

// ---------------- VIEWMODEL ----------------
class CropViewModel : ViewModel() {

    private val db = FirebaseDatabase.getInstance().reference.child("crops")

    private val _uiState = MutableStateFlow(CropUiState())
    val uiState: StateFlow<CropUiState> = _uiState.asStateFlow()

    init {
        observeCrops()
    }

    // ---------------- ALL CROPS ----------------
    private fun observeCrops() {

        db.addValueEventListener(object : ValueEventListener {

            override fun onDataChange(snapshot: DataSnapshot) {

                val list = snapshot.children.mapNotNull { child ->
                    val data = child.value as? Map<String, Any?> ?: return@mapNotNull null
                    Crop.fromSnapshot(data, child.key ?: "")
                }

                _uiState.value = CropUiState(
                    isLoading = false,
                    crops = list
                )
            }

            override fun onCancelled(error: DatabaseError) {
                _uiState.value = CropUiState(
                    isLoading = false,
                    error = error.message
                )
            }
        })
    }

    // ---------------- SINGLE CROP ----------------
    fun getCropById(cropId: String): Flow<Crop?> = callbackFlow {

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {

                val data = snapshot.value as? Map<String, Any?>
                val crop = data?.let { Crop.fromSnapshot(it, cropId) }

                trySend(crop).isSuccess
            }

            override fun onCancelled(error: DatabaseError) {
                close(Throwable(error.message))
            }
        }

        db.child(cropId).addValueEventListener(listener)

        awaitClose {
            db.child(cropId).removeEventListener(listener)
        }
    }

    // ---------------- ADD CROP ----------------
    fun addCrop(name: String, details: String, imageUrl: String) {

        val id = db.push().key ?: return

        val crop = Crop(
            id = id,
            name = name,
            details = details,
            imageUrl = imageUrl,
            stage = 0,
            plantingDate = System.currentTimeMillis().toString(),
            soilMoisture = 50
        )

        db.child(id).setValue(crop.toMap())
    }

    // ---------------- IMAGE UPLOAD ----------------
    fun uploadImage(context: Context, uri: Uri, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val url = CloudinaryUploader.uploadImage(context, uri)
                onComplete(url)
            } catch (e: Exception) {
                onComplete("")
            }
        }
    }

    // ---------------- LOGGING SYSTEM ----------------
    fun logAction(cropId: String, action: String) {

        val logRef = db.child(cropId).child("logs").push()

        logRef.setValue(
            mapOf(
                "type" to action,
                "time" to System.currentTimeMillis()
            )
        )

        if (action == "Watered") {
            db.child(cropId).child("lastWatered")
                .setValue(System.currentTimeMillis().toString())
        }
    }

    // ---------------- ALERT SYSTEM ----------------
    fun getAlert(crop: Crop, growth: Float): String {

        val lastWatered = crop.lastWatered?.toLongOrNull() ?: return ""

        val days = (System.currentTimeMillis() - lastWatered) / (1000 * 60 * 60 * 24)

        return when {
            days > 3 -> "⚠️ Needs water"
            growth < 0.4 && days > 2 -> "🌿 Growth slowed"
            crop.humidity > 85 -> "🐛 High disease risk"
            else -> ""
        }
    }

    // ---------------- AI FEATURES ----------------
    fun pestRisk(crop: Crop): String {
        return when {
            crop.humidity > 85 -> "🐛 High fungal risk"
            crop.temp > 32 -> "🔥 Heat stress risk"
            else -> "🟢 Low pest risk"
        }
    }

    fun irrigationAdvice(crop: Crop): String {
        return when {
            crop.soilMoisture < 30 -> "💧 Irrigate immediately"
            crop.soilMoisture < 50 -> "💧 Irrigate soon"
            else -> "✔ No irrigation needed"
        }
    }

    fun cropStage(stage: Int): String {
        return when (stage) {
            0 -> "🌱 Germination"
            1 -> "🌿 Vegetative"
            2 -> "🌾 Flowering"
            else -> "🚜 Harvest"
        }
    }

    fun updateFullCropData(
        cropId: String,
        farmSize: Float,
        yield: Float,
        temp: Double,
        moisture: Int,
        humidity: Int
    ) {
        val updates = mapOf(
            "farmSize" to farmSize,
            "lastYield" to yield,
            "temp" to temp,
            "soilMoisture" to moisture,
            "humidity" to humidity
        )
        db.child(cropId).updateChildren(updates)
    }

    fun updateCropData(cropId: String, farmSize: Float, actualYield: Float) {
        db.child(cropId).child("farmSize").setValue(farmSize)
        db.child(cropId).child("lastYield").setValue(actualYield)
    }

    fun updateStage(id: String, stage: Int) {
        db.child(id).child("stage").setValue(stage)
    }

    fun deleteCrop(id: String) {
        db.child(id).removeValue()
    }
}