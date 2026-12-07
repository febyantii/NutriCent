
package com.nutricent.app.data.remote

import io.github.jan.supabase.storage.Storage
import java.io.File

class SupabaseStorageService(
    private val storage: Storage
) {

    private val bucketName = "food-images"

    suspend fun uploadFoodImage(
        userId: String,
        foodId: String,
        localPath: String
    ): String? {

        if (localPath.isBlank()) return null

        // Jika sudah berupa URL Supabase, tidak perlu upload ulang
        if (localPath.startsWith("http://") ||
            localPath.startsWith("https://")
        ) {
            return localPath
        }

        val file = File(localPath)

        if (!file.exists()) {
            throw IllegalStateException(
                "File foto tidak ditemukan: $localPath"
            )
        }

        val extension = file.extension.ifBlank { "jpg" }
        val storagePath = "$userId/$foodId.$extension"

        storage.from(bucketName).upload(
            path = storagePath,
            data = file.readBytes()
        ) {
            upsert = true
        }

        return storage.from(bucketName).publicUrl(storagePath)
    }
}
