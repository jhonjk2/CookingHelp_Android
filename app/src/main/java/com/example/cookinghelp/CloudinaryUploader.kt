package com.example.cookinghelp

import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

object CloudinaryUploader {

    private const val CLOUD_NAME = "up9mscqw"
    private const val UPLOAD_PRESET = "cookinghelp_unsigned"

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun uploadImage(
        context: Context,
        imageUri: Uri,
        onResult: (String?, String?) -> Unit
    ) {
        executor.execute {
            try {
                val contentResolver = context.contentResolver
                val imageBytes = contentResolver
                    .openInputStream(imageUri)
                    ?.use { it.readBytes() }
                    ?: throw Exception("Não foi possível ler a fotografia.")

                val boundary = "Boundary-${System.currentTimeMillis()}"
                val connection = URL(
                    "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"
                ).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 30000
                connection.setRequestProperty(
                    "Content-Type",
                    "multipart/form-data; boundary=$boundary"
                )

                connection.outputStream.use { output ->

                    fun writeField(name: String, value: String) {
                        output.write(
                            "--$boundary\r\n".toByteArray()
                        )
                        output.write(
                            "Content-Disposition: form-data; name=\"$name\"\r\n\r\n".toByteArray()
                        )
                        output.write("$value\r\n".toByteArray())
                    }

                    writeField("upload_preset", UPLOAD_PRESET)

                    output.write("--$boundary\r\n".toByteArray())
                    output.write(
                        "Content-Disposition: form-data; name=\"file\"; filename=\"receita.jpg\"\r\n".toByteArray()
                    )
                    output.write(
                        "Content-Type: ${contentResolver.getType(imageUri) ?: "image/jpeg"}\r\n\r\n".toByteArray()
                    )
                    output.write(imageBytes)
                    output.write("\r\n--$boundary--\r\n".toByteArray())
                }

                val responseCode = connection.responseCode

                val responseStream = if (responseCode in 200..299) {
                    connection.inputStream
                } else {
                    connection.errorStream
                }

                val response = responseStream.bufferedReader().use {
                    it.readText()
                }

                connection.disconnect()

                if (responseCode in 200..299) {
                    val imageUrl = JSONObject(response).getString("secure_url")
                    mainHandler.post {
                        onResult(imageUrl, null)
                    }
                } else {
                    val error = JSONObject(response)
                        .optJSONObject("error")
                        ?.optString("message")
                        ?: "Erro ao enviar fotografia."

                    mainHandler.post {
                        onResult(null, error)
                    }
                }

            } catch (e: Exception) {
                mainHandler.post {
                    onResult(null, e.message ?: "Erro desconhecido.")
                }
            }
        }
    }
}
