package com.bolnu.localai.runtime

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.security.MessageDigest

class ModelDownloader(private val context: Context) {
    private val client = OkHttpClient()

    suspend fun download(url: String, fileName: String, sha256: String? = null): File =
        withContext(Dispatchers.IO) {
            require(url.startsWith("https://") || url.startsWith("http://")) { "Invalid model URL" }
            val destination = File(context.filesDir, fileName)
            if (destination.isFile) {
                return@withContext verifyOrDelete(destination, sha256)
            }

            val temporary = File(destination.parentFile, "$fileName.download")
            client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                if (!response.isSuccessful) error("Model download failed: ${response.code}")
                response.body.byteStream().use { input ->
                    temporary.outputStream().use { output -> input.copyTo(output) }
                }
            }
            temporary.renameTo(destination)
            verifyOrDelete(destination, sha256)
        }

    private fun verifyOrDelete(file: File, sha256: String?): File {
        if (sha256 != null) {
            val digest = MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }
            if (!digest.equals(sha256, ignoreCase = true)) {
                file.delete()
                error("Model checksum mismatch")
            }
        }
        return file
    }
}
