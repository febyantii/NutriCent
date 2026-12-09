package com.nutricent.app.data.repositories

import com.nutricent.app.data.local.entities.FoodLogEntity

/** Repository khusus penyimpanan hasil pemindaian makanan. */
class ScannerRepository(
    private val foodRepository: FoodRepository,
    private val notificationRepository: NotificationRepository
) {
    suspend fun saveScannedFood(food: FoodLogEntity) {
        foodRepository.addFood(food)
        notificationRepository.notifyFoodAdded(
            userId = food.userId,
            foodName = food.foodName
        )
    }
}
