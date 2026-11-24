package com.nutricent.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.data.mappers.toStartOfDayMillis
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.repositories.FoodRepository
import com.nutricent.app.data.repositories.UserRepository
import com.nutricent.app.model.MealType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

// =====================================================
// UI STATE
// =====================================================

enum class AnalyticsPeriod(val label: String) {
    DAILY("Harian"),
    WEEKLY("Mingguan"),
    MONTHLY("Bulanan")
}

/** Satu batang grafik. hasData = false berarti belum ada makanan tercatat (bukan angka 0 sungguhan). */
data class ChartPoint(
    val label: String,
    val value: Int,
    val hasData: Boolean,
    val isHighlighted: Boolean = false
)

data class BudgetProjection(
    val monthlyBudget: Int,
    val spentSoFar: Int,
    val projectedTotal: Int,
    val isOverBudget: Boolean,
    val daysElapsed: Int,
    val daysInMonth: Int
)

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val period: AnalyticsPeriod = AnalyticsPeriod.WEEKLY,
    val periodLabel: String = "",

    val isEmpty: Boolean = true,
    val calorieTarget: Int? = null,

    val totalCalories: Int = 0,
    val averageCaloriesPerDay: Int? = null,   // null untuk periode Harian
    val totalSpending: Int = 0,
    val averageSpending: Int? = null,
    val averageLabel: String = "",
    val daysWithData: Int = 0,

    val calorieChart: List<ChartPoint> = emptyList(),
    val spendingChart: List<ChartPoint> = emptyList(),
    val labelStep: Int = 1,

    // Proyeksi selalu untuk bulan berjalan, apa pun filter periodenya
    val projection: BudgetProjection? = null,
    val projectionMessage: String? = null
)

private data class AnalyticsProfile(val calorieTarget: Int?, val monthlyBudget: Int?)

private data class AnalyticsChartData(
    val calories: List<ChartPoint>,
    val spending: List<ChartPoint>,
    val labelStep: Int,
    val daysWithData: Int
)

// =====================================================
// VIEWMODEL
// =====================================================

/**
 * Semua angka dihitung dari Repository (Room) milik user yang sedang login.
 * Saat filter periode diganti, flow lama dibatalkan (flatMapLatest) dan state di-reset
 * ke loading, jadi data periode sebelumnya tidak tertinggal di layar.
 */
class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {

    private val foodRepository = DatabaseModule.provideFoodRepository(application)
    private val userRepository = DatabaseModule.provideUserRepository(application)
    private val userId = AuthRepository().currentUserId()

    private val selectedPeriod = MutableStateFlow(AnalyticsPeriod.WEEKLY)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AnalyticsUiState> =
        combine(selectedPeriod, analyticsTodayFlow()) { period, today -> period to today }
            .flatMapLatest { (period, today) -> observe(period, today) }
            .catch { e ->
                emit(
                    AnalyticsUiState(
                        isLoading = false,
                        period = selectedPeriod.value,
                        errorMessage = e.message ?: "Gagal memuat data analitik"
                    )
                )
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsUiState())

    fun onPeriodSelected(period: AnalyticsPeriod) {
        selectedPeriod.value = period
    }

    private fun observe(period: AnalyticsPeriod, today: LocalDate): Flow<AnalyticsUiState> {
        val id = userId
        if (id.isNullOrBlank()) {
            return flowOf(
                AnalyticsUiState(
                    isLoading = false,
                    period = period,
                    errorMessage = "Sesi login tidak ditemukan. Silakan login ulang."
                )
            )
        }

        val zone = ZoneId.systemDefault()
        val (rangeStart, rangeEnd) = rangeFor(period, today)
        val monthStart = today.withDayOfMonth(1)
        val monthEnd = today.withDayOfMonth(today.lengthOfMonth())

        return combine(
            userRepository.getUser(id),
            foodRepository.getFoodLogsByDate(
                id,
                rangeStart.toStartOfDayMillis(zone),
                rangeEnd.plusDays(1).toStartOfDayMillis(zone) - 1
            ),
            foodRepository.getFoodLogsByDate(
                id,
                monthStart.toStartOfDayMillis(zone),
                monthEnd.plusDays(1).toStartOfDayMillis(zone) - 1
            )
        ) { user, periodLogs, monthLogs ->
            buildState(period, today, zone, user, periodLogs, monthLogs)
        }.onStart {
            emit(AnalyticsUiState(isLoading = true, period = period))
        }
    }

    private fun buildState(
        period: AnalyticsPeriod,
        today: LocalDate,
        zone: ZoneId,
        user: UserEntity?,
        periodLogs: List<FoodLogEntity>,
        monthLogs: List<FoodLogEntity>
    ): AnalyticsUiState {
        val profile = user?.toAnalyticsProfile()
        val target = profile?.calorieTarget?.takeIf { it > 0 }
        val budget = profile?.monthlyBudget?.takeIf { it > 0 }

        val foods = periodLogs.filterNot { it.isDeleted }
        val (start, end) = rangeFor(period, today)
        val byDate = foods.groupBy { it.localDate(zone) }

        val chart = when (period) {
            AnalyticsPeriod.DAILY -> dailyChart(foods)
            AnalyticsPeriod.WEEKLY -> dayChart(start, 7, today, byDate, labelStep = 1, weekdayLabels = true)
            AnalyticsPeriod.MONTHLY -> dayChart(start, end.dayOfMonth, today, byDate, labelStep = 5, weekdayLabels = false)
        }

        val totalCalories = foods.sumOf { it.calories }
        val totalSpending = foods.sumOf { it.price }

        // Hari tanpa data TIDAK dihitung sebagai 0 pada rata-rata
        val averageCalories =
            if (period != AnalyticsPeriod.DAILY && chart.daysWithData > 0) totalCalories / chart.daysWithData else null
        val averageSpending: Int?
        val averageLabel: String
        if (period == AnalyticsPeriod.DAILY) {
            averageSpending = if (foods.isNotEmpty()) totalSpending / foods.size else null
            averageLabel = "per makanan hari ini"
        } else {
            averageSpending = if (chart.daysWithData > 0) totalSpending / chart.daysWithData else null
            averageLabel = "per hari tercatat"
        }

        // Proyeksi budget: rata-rata pengeluaran per hari kalender bulan ini x jumlah hari dalam bulan
        val monthFoods = monthLogs.filterNot { it.isDeleted }
        val spentThisMonth = monthFoods.sumOf { it.price }
        val daysElapsed = today.dayOfMonth
        val daysInMonth = today.lengthOfMonth()
        val projection = if (budget != null && monthFoods.isNotEmpty()) {
            val projected = (spentThisMonth.toDouble() / daysElapsed * daysInMonth).roundToInt()
            BudgetProjection(budget, spentThisMonth, projected, projected > budget, daysElapsed, daysInMonth)
        } else null
        val projectionMessage = when {
            projection != null -> null
            budget == null -> "Budget bulanan belum diatur, jadi proyeksi belum bisa dihitung."
            else -> "Belum ada pengeluaran bulan ini untuk dibuat proyeksi."
        }

        return AnalyticsUiState(
            isLoading = false,
            period = period,
            periodLabel = periodLabel(period, start, end),
            isEmpty = foods.isEmpty(),
            calorieTarget = target,
            totalCalories = totalCalories,
            averageCaloriesPerDay = averageCalories,
            totalSpending = totalSpending,
            averageSpending = averageSpending,
            averageLabel = averageLabel,
            daysWithData = chart.daysWithData,
            calorieChart = chart.calories,
            spendingChart = chart.spending,
            labelStep = chart.labelStep,
            projection = projection,
            projectionMessage = projectionMessage
        )
    }

    // ---------- Grafik ----------

    private fun dailyChart(foods: List<FoodLogEntity>): AnalyticsChartData {
        val grouped = foods.groupBy { it.mealType.toMealTypeSafe() }
        val types = listOf(
            MealType.BREAKFAST to "Breakfast",
            MealType.LUNCH to "Lunch",
            MealType.DINNER to "Dinner",
            MealType.SNACK to "Snack"
        )
        val calories = types.map { (type, label) ->
            val items = grouped[type].orEmpty()
            ChartPoint(label, items.sumOf { it.calories }, items.isNotEmpty())
        }
        val spending = types.map { (type, label) ->
            val items = grouped[type].orEmpty()
            ChartPoint(label, items.sumOf { it.price }, items.isNotEmpty())
        }
        return AnalyticsChartData(calories, spending, 1, if (foods.isEmpty()) 0 else 1)
    }

    private fun dayChart(
        start: LocalDate,
        days: Int,
        today: LocalDate,
        byDate: Map<LocalDate, List<FoodLogEntity>>,
        labelStep: Int,
        weekdayLabels: Boolean
    ): AnalyticsChartData {
        val calories = mutableListOf<ChartPoint>()
        val spending = mutableListOf<ChartPoint>()
        var withData = 0

        for (i in 0 until days) {
            val date = start.plusDays(i.toLong())
            val items = byDate[date].orEmpty()
            val hasData = items.isNotEmpty()
            if (hasData) withData++

            val label = if (weekdayLabels) {
                date.dayOfWeek.getDisplayName(TextStyle.SHORT, ID_LOCALE)
            } else {
                date.dayOfMonth.toString()
            }
            val highlight = date == today
            calories += ChartPoint(label, items.sumOf { it.calories }, hasData, highlight)
            spending += ChartPoint(label, items.sumOf { it.price }, hasData, highlight)
        }
        return AnalyticsChartData(calories, spending, labelStep, withData)
    }

    private fun rangeFor(period: AnalyticsPeriod, today: LocalDate): Pair<LocalDate, LocalDate> =
        when (period) {
            AnalyticsPeriod.DAILY -> today to today
            AnalyticsPeriod.WEEKLY -> {
                val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                monday to monday.plusDays(6)
            }
            AnalyticsPeriod.MONTHLY -> today.withDayOfMonth(1) to today.withDayOfMonth(today.lengthOfMonth())
        }

    private fun periodLabel(period: AnalyticsPeriod, start: LocalDate, end: LocalDate): String =
        when (period) {
            AnalyticsPeriod.DAILY -> start.format(FULL_DATE)
            AnalyticsPeriod.WEEKLY -> "${start.format(DAY_MONTH)} - ${end.format(DAY_MONTH)} ${end.year}"
            AnalyticsPeriod.MONTHLY -> start.format(MONTH_YEAR)
        }

    private companion object {
        val ID_LOCALE: Locale = Locale.forLanguageTag("id-ID")
        val FULL_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID_LOCALE)
        val DAY_MONTH: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", ID_LOCALE)
        val MONTH_YEAR: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", ID_LOCALE)
    }
}

// =====================================================
// HELPER
// =====================================================

/** Emit tanggal lokal perangkat sekarang, lalu emit lagi tepat setelah tengah malam. */
private fun analyticsTodayFlow(): Flow<LocalDate> = flow {
    while (true) {
        val now = LocalDateTime.now()
        emit(now.toLocalDate())
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
        delay(Duration.between(now, nextMidnight).toMillis() + 1_000)
    }
}

private fun FoodLogEntity.localDate(zone: ZoneId): LocalDate =
    Instant.ofEpochMilli(consumedAt).atZone(zone).toLocalDate()

private fun String.toMealTypeSafe(): MealType =
    runCatching { MealType.valueOf(uppercase()) }.getOrDefault(MealType.SNACK)

/** Samakan cara baca field dengan toProfileInfo() di HomeViewModel. */
private fun UserEntity.toAnalyticsProfile() = AnalyticsProfile(
    calorieTarget = dailyCalorieTarget?.toInt(),
    monthlyBudget = monthlyBudget?.toInt()
)

// =====================================================
// FACTORY
// =====================================================

class AnalyticsViewModelFactory(
    private val foodRepository: FoodRepository,
    private val userRepository: UserRepository,
    private val userId: String?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        AnalyticsViewModel(foodRepository, userRepository, userId) as T
}