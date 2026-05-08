package com.example.agrismart.imageanalyzer



import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions

fun analyzeImage(bitmap: Bitmap, onResult: (String) -> Unit) {

    val image = InputImage.fromBitmap(bitmap, 0)

    val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.DEFAULT_OPTIONS,
    )

    labeler.process(image)
        .addOnSuccessListener { labels ->
            if (labels.isNotEmpty()) {
                onResult(labels[0].text)
            } else {
                onResult("No crop detected 🌿")
            }
        }
        .addOnFailureListener {
            onResult("Analysis failed ❌")
        }
}