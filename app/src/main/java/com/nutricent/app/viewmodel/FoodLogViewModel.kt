package com.nutricent.app.viewmodel

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.R
import com.nutricent.app.data.DummyData
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.repositories.FoodRepository
import com.nutricent.app.data.repositories.NotificationRepository
import com.nutricent.app.data.repositories.UserRepository
import com.nutricent.app.data.workers.SyncScheduler
import com.nutricent.app.data.mappers.toEntity
import com.nutricent.app.data.mappers.toUiModel
import com.nutricent.app.model.FoodLog
import com.nutricent.app.model.MealType
import com.nutricent.app.model.UserProfile
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Shared ViewModel untuk Home, Journal, dan Detail.
 *
 * Data utama berasal dari Room melalui Repository.
 * DummyData hanya dipakai sementara untuk preview hasil scan dari ScannerScreen
 * yang saat ini masih berupa mockup.
 */
class FoodLogViewModel(application: Application) : AndroidViewModel(application) {

    private val foodRepository: FoodRepository =
        DatabaseModule.provideFoodRepository(application)

    private val userRepository: UserRepository =
        DatabaseModule.provideUserRepository(application)

    private val notificationRepository: NotificationRepository =
        DatabaseModule.provideNotificationRepository(application)

    private val authRepository = AuthRepository()

    private val _foods = mutableStateListOf<FoodLog>()

    var userProfile by mutableStateOf(
        UserProfile(
            name = "",
            email = "",
            dailyCalorieTarget = 0,
            dailyBudget = 0
        )
    )
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var activeUserId: String? = null
    private var foodCollectionJob: Job? = null
    private var userCollectionJob: Job? = null
    private val uiIdByEntityId = mutableMapOf<String, Int>()
    private var nextUiId = 1

    // ---------- State ----------

    var selectedDate: LocalDate by mutableStateOf(LocalDate.now())
        private set

    /** null = semua kategori */
    var mealFilter: MealType? by mutableStateOf(null)
        private set

    // ---------- Derived state ----------

    val foodsOfSelectedDate: List<FoodLog> by derivedStateOf {
        _foods
            .filter { it.date == selectedDate }
            .sortedBy { it.mealType.ordinal }
    }

    val filteredFoods: List<FoodLog> by derivedStateOf {
        mealFilter?.let { type ->
            foodsOfSelectedDate.filter { it.mealType == type }
        } ?: foodsOfSelectedDate
    }

    val totalCalories: Int by derivedStateOf {
        foodsOfSelectedDate.sumOf { it.calories }
    }

    val totalSpent: Int by derivedStateOf {
        foodsOfSelectedDate.sumOf { it.price }
    }

    /** Pengeluaran bulan yang sedang dipilih, untuk progress budget bulanan di Home. */
    val monthlySpent: Int by derivedStateOf {
        _foods
            .filter {
                it.date.year == selectedDate.year &&
                        it.date.month == selectedDate.month
            }
            .sumOf { it.price }
    }

    val remainingCalories: Int by derivedStateOf {
        userProfile.dailyCalorieTarget - totalCalories
    }

    val remainingBudget: Int by derivedStateOf {
        userProfile.dailyBudget - monthlySpent
    }

    val isOverCalorie: Boolean by derivedStateOf {
        totalCalories > userProfile.dailyCalorieTarget
    }

    val isOverBudget: Boolean by derivedStateOf {
        monthlySpent > userProfile.dailyBudget
    }

    val calorieProgress: Float by derivedStateOf {
        val target = userProfile.dailyCalorieTarget
        if (target <= 0) 0f
        else (totalCalories.toFloat() / target).coerceIn(0f, 1f)
    }

    val budgetProgress: Float by derivedStateOf {
        val budget = userProfile.dailyBudget
        if (budget <= 0) 0f
        else (monthlySpent.toFloat() / budget).coerceIn(0f, 1f)
    }

    /**
     * Dipanggil AppNavHost setelah login/register berhasil.
     * ViewModel dibuat sebelum login, sehingga user ID tidak boleh diambil hanya
     * sekali di init{}.
     */
    fun onUserAuthenticated() {
        val userId = authRepository.currentUserId()

        if (userId.isNullOrBlank()) {
            errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
            return
        }

        if (activeUserId == userId && foodCollectionJob?.isActive == true) {
            return
        }

        activeUserId = userId
        errorMessage = null
        _foods.clear()
        uiIdByEntityId.clear()
        nextUiId = 1

        foodCollectionJob?.cancel()
        userCollectionJob?.cancel()

        foodCollectionJob = viewModelScope.launch {
            foodRepository.getAllFoodLogs(userId).collect { entities ->
                val mappedFoods = entities.map { entity ->
                    val uiId = uiIdByEntityId.getOrPut(entity.id) {
                        nextUiId++
                    }
                    entity.toUiModel(
                        uiId = uiId,
                        imageRes = R.drawable.ic_launcher_foreground
                    )
                }

                _foods.clear()
                _foods.addAll(mappedFoods)
            }
        }

        userCollectionJob = viewModelScope.launch {
            userRepository.getUser(userId).collect { user ->
                if (user != null) {
                    userProfile = user.toUiProfile()
                }
            }
        }

        // Meminta sync segera setelah session tersedia.
        SyncScheduler.scheduleOneTimeSync(
            context = getApplication<Application>(),
            userId = userId
        )
    }

    // ---------- Date/filter actions ----------

    fun selectDate(date: LocalDate) {
        selectedDate = date
    }

    fun selectMealFilter(type: MealType?) {
        mealFilter = type
    }

    fun foodsOf(type: MealType): List<FoodLog> {
        return foodsOfSelectedDate.filter { it.mealType == type }
    }

    /** ID Int untuk route Detail. Hasil scan 99 masih dummy sampai Scanner diganti Claudia. */
    fun getFoodById(id: Int): FoodLog? {
        return _foods.find { it.id == id }
            ?: if (id == DummyData.SCANNED_FOOD_ID) DummyData.scannedFood else null
    }

    /**
     * Tambah atau edit food log.
     * Jika entityId ada, data diperbarui. Jika belum ada, dibuat UUID baru.
     */
    fun saveFood(food: FoodLog) {
        val userId = activeUserId ?: authRepository.currentUserId()

        if (userId.isNullOrBlank()) {
            errorMessage = "Kamu belum login. Food log tidak dapat disimpan."
            return
        }

        viewModelScope.launch {
            try {
                val existingEntity = food.entityId?.let { id ->
                    foodRepository.getFoodLogById(id, userId)
                }

                if (existingEntity != null) {
                    val updatedEntity = food.toEntity(
                        userId = userId,
                        now = System.currentTimeMillis()
                    ).copy(
                        id = existingEntity.id,
                        imageUrl = existingEntity.imageUrl,
                        createdAt = existingEntity.createdAt,
                        updatedAt = System.currentTimeMillis()
                    )

                    foodRepository.updateFood(updatedEntity)
                } else {
                    val newEntityId = food.entityId ?: UUID.randomUUID().toString()
                    val newUiId = if (food.id > 0 && food.id != DummyData.SCANNED_FOOD_ID) {
                        food.id
                    } else {
                        nextUiId++
                    }

                    val newFood = food.copy(
                        id = newUiId,
                        entityId = newEntityId
                    )

                    val newEntity = newFood.toEntity(
                        userId = userId,
                        now = System.currentTimeMillis()
                    ).copy(id = newEntityId)

                    // Pertahankan ID UI yang dipakai saat membuka Detail setelah Flow Room memancarkan data.
                    uiIdByEntityId[newEntityId] = newUiId
                    foodRepository.addFood(newEntity)
                    notificationRepository.notifyFoodAdded(userId, newEntity.foodName)
                }

                errorMessage = null
                SyncScheduler.scheduleOneTimeSync(
                    context = getApplication<Application>(),
                    userId = userId
                )
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Gagal menyimpan food log."
            }
        }
    }

    /** Soft delete berdasarkan UUID Room, bukan ID Int dari UI. */
    fun deleteFood(id: Int) {
        val food = _foods.find { it.id == id } ?: return
        val entityId = food.entityId ?: return
        val userId = activeUserId ?: authRepository.currentUserId()

        if (userId.isNullOrBlank()) {
            errorMessage = "Sesi pengguna tidak ditemukan."
            return
        }

        viewModelScope.launch {
            try {
                foodRepository.deleteFood(
                    id = entityId,
                    userId = userId
                )

                errorMessage = null
                SyncScheduler.scheduleOneTimeSync(
                    context = getApplication<Application>(),
                    userId = userId
                )
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Gagal menghapus food log."
            }
        }
    }

    private fun UserEntity.toUiProfile(): UserProfile {
        return UserProfile(
            name = fullName,
            email = email,
            dailyCalorieTarget = dailyCalorieTarget,
            // Model UI saat ini menamai field ini dailyBudget, sedangkan DB menyimpan monthlyBudget.
            // Nilai monthlyBudget diteruskan apa adanya; perhitungan bulanan perlu disesuaikan di Home.
            dailyBudget = monthlyBudget.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        )
    }
}
