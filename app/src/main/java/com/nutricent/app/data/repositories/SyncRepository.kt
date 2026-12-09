
package com.nutricent.app.data.repositories

import android.util.Log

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
        Log.i(TAG, "SYNC_STARTED userId=$userId")

        var foodSynced = 0
        var weightSynced = 0
        var profileSynced = false
        var failed = 0

        // =====================================
        // 1. PUSH FOOD LOGS + UPLOAD FOOD IMAGE
        // =====================================

        val pendingFoods = foodRepository.getPendingSync(userId)
        Log.i(TAG, "PENDING_FOOD userId=$userId count=${pendingFoods.size}")

        for (food in pendingFoods) {
            Log.d(TAG, "FOOD_PUSH_STARTED id=${food.id} updatedAt=${food.updatedAt}")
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
                Log.i(TAG, "FOOD_PUSH_SUCCESS id=${food.id}")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                foodRepository.markAsFailed(
                    id = food.id,
                    userId = userId,
                    updatedAt = food.updatedAt
                )
                failed++
                Log.e(TAG, "FOOD_PUSH_FAILED id=${food.id} userId=$userId error=${e.message}", e)
            }
        }

        // =====================================
        // 2. PUSH WEIGHT LOGS
        // =====================================

        val pendingWeights = weightRepository.getPendingSync(userId)
        Log.i(TAG, "PENDING_WEIGHT userId=$userId count=${pendingWeights.size}")

        for (weight in pendingWeights) {
            Log.d(TAG, "WEIGHT_PUSH_STARTED id=${weight.id} updatedAt=${weight.updatedAt}")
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
                Log.i(TAG, "WEIGHT_PUSH_SUCCESS id=${weight.id}")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                weightRepository.markAsFailed(
                    id = weight.id,
                    userId = userId,
                    updatedAt = weight.updatedAt
                )
                failed++
                Log.e(TAG, "WEIGHT_PUSH_FAILED id=${weight.id} userId=$userId error=${e.message}", e)
            }
        }

        // =====================================
        // 3. PUSH USER PROFILE
        // =====================================

        val pendingUsers = userRepository.getPendingSync()
            .filter { it.id == userId }

        val user = pendingUsers.firstOrNull()
        Log.i(TAG, "PENDING_PROFILE userId=$userId count=${pendingUsers.size}")

        if (user != null) {
            Log.d(TAG, "PROFILE_PUSH_STARTED id=${user.id} updatedAt=${user.updatedAt}")
            try {
                userService.upsertProfile(
                    user.toRemoteDto()
                )

                userRepository.markAsSynced(
                    userId = user.id,
                    updatedAt = user.updatedAt
                )

                profileSynced = true
                Log.i(TAG, "PROFILE_PUSH_SUCCESS id=${user.id}")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                userRepository.markAsFailed(user.id, user.updatedAt)
                failed++
                Log.e(TAG, "PROFILE_PUSH_FAILED id=${user.id} userId=$userId error=${e.message}", e)
            }
        }

        // =====================================
        // 4. PULL SYNC
        // Supabase -> Room
        // =====================================

        try {
            Log.i(TAG, "PULL_STARTED userId=$userId")
            pullAll(userId)
            Log.i(TAG, "PULL_SUCCESS userId=$userId")

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed++
            Log.e(TAG, "PULL_FAILED userId=$userId error=${e.message}", e)
        }

        // =====================================
        // 5. RETURN SYNC RESULT
        // =====================================

        Log.i(
            TAG,
            "SYNC_FINISHED userId=$userId foodSynced=$foodSynced " +
                    "weightSynced=$weightSynced profileSynced=$profileSynced failed=$failed"
        )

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
        Log.d(TAG, "PULL_FOOD_STARTED userId=$userId")

        // Pull Food Logs
        val remoteFoods = foodService.getFoodLogs(userId)

        Log.i(TAG, "PULL_FOOD_RECEIVED userId=$userId count=${remoteFoods.size}")
        remoteFoods.forEach { remote ->
            foodRepository.applyRemoteFood(
                remote.toEntity()
            )
        }

        // Pull Weight Logs
        val remoteWeights = weightService.getWeightLogs(userId)
        Log.i(TAG, "PULL_WEIGHT_RECEIVED userId=$userId count=${remoteWeights.size}")

        remoteWeights.forEach { remote ->
            weightRepository.applyRemoteWeight(
                remote.toEntity()
            )
        }

        // Pull User Profile
        val remoteProfile = userService.getProfile(userId)
        Log.i(TAG, "PULL_PROFILE_RECEIVED userId=$userId exists=${remoteProfile != null}")

        if (remoteProfile != null) {
            userRepository.applyRemoteUser(
                remoteProfile.toEntity()
            )
        }
    }

    companion object {
        private const val TAG = "NutriCentSync"
    }
}
