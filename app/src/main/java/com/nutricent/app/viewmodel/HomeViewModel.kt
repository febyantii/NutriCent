package com.nutricent.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.data.mappers.toStartOfDayMillis
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.model.MealType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// ---------- UI State ----------

/** Ringkasan satu jenis makan (Breakfast/Lunch/Dinner/Snack) untuk hari ini. */
data class MealSummary(
    val mealType: MealType,
    val foodNames: List<String>,
    val calories: Int,
    val imageUrl: String? = null
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val dateLabel: String = "",

    // Profil
    val hasProfile: Boolean = false,
    val userName: String = "",

    // Kalori (hanya data tanggal hari ini)
    val consumedCalories: Int = 0,
    val calorieTarget: Int? = null,
    val remainingCalories: Int? = null, // negatif = melebihi target

    // Pengeluaran
    val todaySpending: Int = 0,          // hari ini
    val monthlyBudget: Int? = null,
    val monthSpending: Int = 0,          // bulan berjalan
    val remainingBudget: Int? = null,    // negatif = melebihi budget

    // Ringkasan makanan hari ini
    val meals: List<MealSummary> = emptyList(),
    val totalFoodCount: Int = 0,

    val recommendation: String = ""
) {
    val hasFoodToday: Boolean get() = totalFoodCount > 0
}

/** Data profil yang dibutuhkan Home, dipisah supaya perubahan field UserEntity cukup di satu tempat. */
private data class ProfileInfo(
    val name: String?,
    val calorieTarget: Int?,
    val monthlyBudget: Int?
)

// ---------- ViewModel ----------

/**
 * Semua data berasal dari Repository (Room) lewat Flow, jadi Home otomatis ikut berubah
 * saat makanan ditambah, diedit, atau dihapus. Tanggal mengikuti tanggal lokal perangkat
 * dan diperbarui otomatis saat pergantian hari.
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val foodRepository = DatabaseModule.provideFoodRepository(application)
    private val userRepository = DatabaseModule.provideUserRepository(application)
    private val userId = AuthRepository().currentUserId()

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = todayFlow()
        .flatMapLatest { today -> observe(today) }
        .catch { e ->
            emit(
                HomeUiState(
                    isLoading = false,
                    errorMessage = e.message ?: "Gagal memuat data Home"
                )
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private fun observe(today: LocalDate): Flow<HomeUiState> {
        val dateLabel = today.format(DATE_FORMATTER)
        val id = userId

        if (id.isNullOrBlank()) {
            return flowOf(
                HomeUiState(
                    isLoading = false,
                    dateLabel = dateLabel,
                    errorMessage = "Sesi login tidak ditemukan. Silakan login ulang."
                )
            )
        }

        val zone = ZoneId.systemDefault()
        // end = awal hari berikutnya - 1 ms, aman untuk query inklusif maupun eksklusif
        val dayStart = today.toStartOfDayMillis(zone)
        val dayEnd = today.plusDays(1).toStartOfDayMillis(zone) - 1
        val monthStartDate = today.withDayOfMonth(1)
        val monthStart = monthStartDate.toStartOfDayMillis(zone)
        val monthEnd = monthStartDate.plusMonths(1).toStartOfDayMillis(zone) - 1

        return combine(
            userRepository.getUser(id),
            foodRepository.getFoodLogsByDate(id, dayStart, dayEnd),
            foodRepository.getFoodLogsByDate(id, monthStart, monthEnd)
        ) { user, dayLogs, monthLogs ->
            buildState(dateLabel, user, dayLogs, monthLogs)
        }
    }

    private fun buildState(
        dateLabel: String,
        user: UserEntity?,
        dayLogs: List<FoodLogEntity>,
        monthLogs: List<FoodLogEntity>
    ): HomeUiState {
        val dayFoods = dayLogs.filterNot { it.isDeleted }
        val monthFoods = monthLogs.filterNot { it.isDeleted }
        val profile = user?.toProfileInfo()

        val target = profile?.calorieTarget?.takeIf { it > 0 }
        val budget = profile?.monthlyBudget?.takeIf { it > 0 }

        val consumed = dayFoods.sumOf { it.calories }
        val todaySpending = dayFoods.sumOf { it.price }
        val monthSpending = monthFoods.sumOf { it.price }
        val protein = dayFoods.sumOf { it.protein }
        val remainingBudget = budget?.let { it - monthSpending }

        val grouped = dayFoods.groupBy { it.mealType.toMealType() }
        val meals = listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER, MealType.SNACK)
            .map { type ->
                val items = grouped[type].orEmpty()
                MealSummary(
                    mealType = type,
                    foodNames = items.map { it.foodName },
                    calories = items.sumOf { it.calories },
                    imageUrl = items.firstNotNullOfOrNull { food ->
                        food.imageUrl?.takeIf { it.isNotBlank() }
                    }
                )
            }

        return HomeUiState(
            isLoading = false,
            dateLabel = dateLabel,
            hasProfile = user != null,
            userName = profile?.name.orEmpty(),
            consumedCalories = consumed,
            calorieTarget = target,
            remainingCalories = target?.let { it - consumed },
            todaySpending = todaySpending,
            monthlyBudget = budget,
            monthSpending = monthSpending,
            remainingBudget = remainingBudget,
            meals = meals,
            totalFoodCount = dayFoods.size,
            recommendation = recommend(
                consumed = consumed,
                target = target,
                protein = protein,
                foodCount = dayFoods.size,
                overBudget = remainingBudget != null && remainingBudget < 0
            )
        )
    }

    private fun recommend(
        consumed: Int,
        target: Int?,
        protein: Double,
        foodCount: Int,
        overBudget: Boolean
    ): String = when {
        target == null -> "Atur target kalori di profil kamu supaya pemantauan asupan lebih akurat."
        foodCount == 0 -> "Belum ada makanan tercatat hari ini. Yuk catat makanan pertamamu!"
        consumed > target -> "Kalori hari ini sudah melebihi target. Pilih menu yang lebih ringan untuk sisa hari ini ya."
        overBudget -> "Budget bulan ini sudah terlampaui. Coba masak sendiri atau pilih menu yang lebih hemat."
        protein < 40 -> "Jaga asupan protein kamu! Bisa bantu kenyang lebih lama dan menjaga massa otot."
        else -> "Asupan hari ini sudah seimbang. Pertahankan ya!"
    }

    private companion object {
        val DATE_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"))
    }
}

// ---------- Helper ----------

/** Emit tanggal lokal perangkat sekarang, lalu emit lagi tepat setelah tengah malam. */
private fun todayFlow(): Flow<LocalDate> = flow {
    while (true) {
        val now = LocalDateTime.now()
        emit(now.toLocalDate())
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
        delay(Duration.between(now, nextMidnight).toMillis() + 1_000)
    }
}

private fun String.toMealType(): MealType =
    runCatching { MealType.valueOf(uppercase()) }.getOrDefault(MealType.SNACK)

/**
 * SESUAIKAN nama field di bawah dengan UserEntity milik Feby
 * (name / dailyCalorieTarget / monthlyBudget hanyalah tebakan).
 */
private fun UserEntity.toProfileInfo() = ProfileInfo(
    name = fullName,
    calorieTarget = dailyCalorieTarget?.toInt(),
    monthlyBudget = monthlyBudget?.toInt()
)
