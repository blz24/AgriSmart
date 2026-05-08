package com.example.agrismart.data.cloudinary

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL

object CloudinaryUploader {

    private const val CLOUD_NAME = "ddlc31ao6"
    private const val UPLOAD_PRESET = "cropstorage"

    suspend fun uploadImage(context: Context, uri: Uri): String {
        return withContext(Dispatchers.IO) {

            try {
                val url = URL("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
                val connection = url.openConnection() as HttpURLConnection

                connection.doOutput = true
                connection.requestMethod = "POST"

                val boundary = "Boundary-${System.currentTimeMillis()}"

                connection.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )

                val outputStream = DataOutputStream(connection.outputStream)

                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: throw Exception("Cannot open image")

                // FILE
                outputStream.writeBytes("--$boundary\r\n")
                outputStream.writeBytes(
                    "Content-Disposition: form-data; name=\"file\"; filename=\"image.jpg\"\r\n"
                )
                outputStream.writeBytes("Content-Type: image/jpeg\r\n\r\n")

                inputStream.copyTo(outputStream)
                inputStream.close()

                outputStream.writeBytes("\r\n")

                // PRESET
                outputStream.writeBytes("--$boundary\r\n")
                outputStream.writeBytes(
                    "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n"
                )
                outputStream.writeBytes(UPLOAD_PRESET)
                outputStream.writeBytes("\r\n")

                outputStream.writeBytes("--$boundary--\r\n")
                outputStream.flush()
                outputStream.close()

                val responseCode = connection.responseCode

                val response = if (responseCode in 200..299) {
                    connection.inputStream.bufferedReader().readText()
                } else {
                    connection.errorStream?.bufferedReader()?.readText() ?: ""
                }

                if (response.isBlank()) {
                    throw Exception("Empty response from server")
                }

                val json = JSONObject(response)

                // 🔥 IMPORTANT: show real error
                if (json.has("error")) {
                    val errorMsg = json.getJSONObject("error").getString("message")
                    throw Exception(errorMsg)
                }

                return@withContext json.getString("secure_url")

            } catch (e: Exception) {
                e.printStackTrace()
                throw e // 🔥 DON'T SILENTLY FAIL
            }
        }
    }
}