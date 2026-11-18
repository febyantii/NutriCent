
package com.nutricent.app.data.remote

import com.nutricent.app.data.remote.dto.ProfileRemoteDto
import io.github.jan.supabase.postgrest.from

class SupabaseUserService {

    private val client = SupabaseClientProvider.client

    suspend fun getProfile(userId: String): ProfileRemoteDto? {
        return client.from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeList<ProfileRemoteDto>()
            .firstOrNull()
    }

    suspend fun upsertProfile(profile: ProfileRemoteDto) {
        client.from("profiles").upsert(profile)
    }
}
