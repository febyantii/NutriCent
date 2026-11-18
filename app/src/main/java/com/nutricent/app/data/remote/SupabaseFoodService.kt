
package com.nutricent.app.data.remote

import com.nutricent.app.data.remote.dto.FoodRemoteDto
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant

class SupabaseFoodService {

    private val client = SupabaseClientProvider.client


    suspend fun getFoodLogs(userId: String): List<FoodRemoteDto> {
        return client.from("food_logs")
            .select {
                filter {
                    eq("user_id", userId)
                }
            }
            .decodeList<FoodRemoteDto>()
    }

    suspend fun upsertFood(food: FoodRemoteDto) {
        client.from("food_logs").upsert(food)
    }

    suspend fun deleteFood(id: String, userId: String) {
        val existing = client.from("food_logs")
            .select {
                filter {
                    eq("id", id)
                    eq("user_id", userId)
                }
            }
            .decodeList<FoodRemoteDto>()
            .firstOrNull() ?: return

        client.from("food_logs").upsert(
            existing.copy(
                isDeleted = true,
                updatedAt = Instant.now().toString()
            )
        )
    }
}
