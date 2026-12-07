
package com.nutricent.app.data.repositories

import com.nutricent.app.data.remote.SupabaseFoodService
import com.nutricent.app.data.remote.SupabaseUserService
import com.nutricent.app.data.remote.SupabaseWeightService
import com.nutricent.app.data.remote.SupabaseStorageService
import com.nutricent.app.data.remote.toRemoteDto
import com.nutricent.app.data.remote.toEntity
import kotlinx.coroutines.CancellationException

class SyncRepository(
    private val foodRepository: FoodRepository,
    private val userRepository: UserRepository,
    private val weightRepository: WeightRepository,
    private val foodService: SupabaseFoodService,
    private val userService: SupabaseUserService,
    private val weightService: SupabaseWeightService,
    private val storageService: SupabaseStorageService
) {

    /**
     * PUSH SYNC
     * Room -> Supabase
     *
     * PULL SYNC
     * Supabase -> Room
     */
    suspend fun syncAll(userId: String): SyncResult {

        var foodSynced = 0
        var weightSynced = 0
        var profileSynced = false
        var failed = 0

        // =====================================
        // 1. PUSH FOOD LOGS + UPLOAD FOOD IMAGE
        // =====================================

        val pendingFoods = foodRepository.getPendingSync(userId)

        for (food in pendingFoods) {
            try {
                var imageUrl = food.imageUrl

                // Upload hanya jika masih berupa path lokal
                if (!imageUrl.isNullOrBlank() &&
                    !imageUrl.startsWith("http://") &&
                    !imageUrl.startsWith("https://")
                ) {
                    val uploadedUrl = storageService.uploadFoodImage(
                        userId = userId,
                        foodId = food.id,
                        localPath = imageUrl
                    )

                    if (!uploadedUrl.isNullOrBlank()) {
                        imageUrl = uploadedUrl

                        // Update URL foto di Room
                        foodRepository.updateFoodImageUrl(
                            id = food.id,
                            userId = userId,
                            imageUrl = uploadedUrl
                        )
                    }
                }

                // Kirim food log ke Supabase
                foodService.upsertFood(
                    food.copy(
                        imageUrl = imageUrl
                    ).toRemoteDto()
                )

                foodRepository.markAsSynced(
                    id = food.id,
                    userId = userId,
                    updatedAt = food.updatedAt
                )

                foodSynced++

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                foodRepository.markAsFailed(
                    food.id,
                    userId
                )
                failed++
            }
        }

        // =====================================
        // 2. PUSH WEIGHT LOGS
        // =====================================

        val pendingWeights = weightRepository.getPendingSync(userId)

        for (weight in pendingWeights) {
            try {
                weightService.upsertWeightLog(
                    weight.toRemoteDto()
                )

                weightRepository.markAsSynced(
                    id = weight.id,
                    userId = userId,
                    updatedAt = weight.updatedAt
                )

                weightSynced++

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                weightRepository.markAsFailed(
                    weight.id,
                    userId
                )
                failed++
            }
        }

        // =====================================
        // 3. PUSH USER PROFILE
        // =====================================

        val pendingUsers = userRepository.getPendingSync()
            .filter { it.id == userId }

        val user = pendingUsers.firstOrNull()

        if (user != null) {
            try {
                userService.upsertProfile(
                    user.toRemoteDto()
                )

                userRepository.markAsSynced(
                    userId = user.id,
                    updatedAt = user.updatedAt
                )

                profileSynced = true

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                userRepository.markAsFailed(user.id)
                failed++
            }
        }

        // =====================================
        // 4. PULL SYNC
        // Supabase -> Room
        // =====================================

        try {
            pullAll(userId)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed++
        }

        // =====================================
        // 5. RETURN SYNC RESULT
        // =====================================

        return SyncResult(
            foodSynced = foodSynced,
            weightSynced = weightSynced,
            profileSynced = profileSynced,
            failed = failed
        )
    }

    /**
     * Mengambil data dari Supabase
     * kemudian menyimpannya ke Room.
     */
    suspend fun pullAll(userId: String) {

        // Pull Food Logs
        val remoteFoods = foodService.getFoodLogs(userId)

        remoteFoods.forEach { remote ->
            foodRepository.applyRemoteFood(
                remote.toEntity()
            )
        }

        // Pull Weight Logs
        val remoteWeights = weightService.getWeightLogs(userId)

        remoteWeights.forEach { remote ->
            weightRepository.applyRemoteWeight(
                remote.toEntity()
            )
        }

        // Pull User Profile
        val remoteProfile = userService.getProfile(userId)

        if (remoteProfile != null) {
            userRepository.applyRemoteUser(
                remoteProfile.toEntity()
            )
        }
    }
}
