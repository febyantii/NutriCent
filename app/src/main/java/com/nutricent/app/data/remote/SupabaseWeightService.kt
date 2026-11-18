
package com.nutricent.app.data.remote

import com.nutricent.app.data.remote.dto.WeightRemoteDto
import io.github.jan.supabase.postgrest.from
import java.time.Instant

class SupabaseWeightService {

    private val client = SupabaseClientProvider.client


    suspend fun getWeightLogs(userId: String): List<WeightRemoteDto> {
        return client.from("weight_logs")
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<WeightRemoteDto>()
    }

    suspend fun upsertWeightLog(log: WeightRemoteDto) {
        client.from("weight_logs").upsert(log)
    }

    suspend fun deleteWeightLog(id: String, userId: String) {
        val existing = client.from("weight_logs")
            .select {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
            .decodeList<WeightRemoteDto>()
            .firstOrNull() ?: return

        client.from("weight_logs").upsert(
            existing.copy(
                isDeleted = true,
                updatedAt = Instant.now().toString()
            )
        )
    }
}
