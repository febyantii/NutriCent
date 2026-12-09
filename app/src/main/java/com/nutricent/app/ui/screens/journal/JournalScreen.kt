package com.nutricent.app.ui.screens.journal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.nutricent.app.R
import com.nutricent.app.model.FoodLog
import com.nutricent.app.model.MealType
import com.nutricent.app.ui.components.AppBottomBar
import com.nutricent.app.ui.components.BottomTab
import com.nutricent.app.ui.components.ThemeSettingsMenu
import com.nutricent.app.ui.theme.NutriCentTheme
import com.nutricent.app.ui.theme.homeNotificationRed
import com.nutricent.app.ui.theme.journalActionRed
import com.nutricent.app.ui.theme.journalBorder
import com.nutricent.app.ui.theme.journalDarkGreen
import com.nutricent.app.ui.theme.journalDateBackground
import com.nutricent.app.ui.theme.journalGray
import com.nutricent.app.ui.theme.journalGreen
import com.nutricent.app.ui.theme.journalMenuIcon
import com.nutricent.app.ui.theme.journalMint
import com.nutricent.app.ui.theme.journalSubtitle
import com.nutricent.app.ui.theme.journalText
import com.nutricent.app.viewmodel.FoodLogViewModel
import java.io.File
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.launch

private data class YearRangePreset(
    val startYear: Int,
    val endYear: Int
) {
    val label: String get() = "$startYear–$endYear"
}

private fun yearRangeFor(year: Int): YearRangePreset {
    return when {
        year in 2020..2030 -> YearRangePreset(2020, 2030)
        year > 2030 -> {
            val offset = ((year - 2031) / 10) * 10
            val start = 2031 + offset
            YearRangePreset(start, start + 9)
        }
        else -> {
            val start = Math.floorDiv(year, 10) * 10
            YearRangePreset(start, start + 9)
        }
    }
}

private fun previousYearRange(current: YearRangePreset): YearRangePreset {
    return yearRangeFor(current.startYear - 1)
}

private fun nextYearRange(current: YearRangePreset): YearRangePreset {
    return yearRangeFor(current.endYear + 1)
}

@Composable
fun JournalScreen(
    foodLogViewModel: FoodLogViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    hasUnreadNotifications: Boolean = false
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var showMonthCalendarDialog by remember { mutableStateOf(false) }
    var selectedFood by remember { mutableStateOf<FoodLog?>(null) }

    val selectedDate = foodLogViewModel.selectedDate
    val foods = foodLogViewModel.foodsOfSelectedDate
    val totalCalories = foodLogViewModel.totalCalories
    val totalExpense = foodLogViewModel.totalSpent
    val calorieTarget = foodLogViewModel.userProfile.dailyCalorieTarget

    LaunchedEffect(Unit) {
        foodLogViewModel.onUserAuthenticated()
        foodLogViewModel.selectDate(selectedDate)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AppBottomBar(
                selected = BottomTab.JOURNAL,
                onHomeClick = onNavigateToHome,
                onJournalClick = {},
                onScanClick = onNavigateToScanner,
                onAnalyticsClick = onNavigateToAnalytics,
                onProfileClick = onNavigateToProfile,
                onComingSoon = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Segera hadir")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                JournalHeader(
                    selectedDate = selectedDate,
                    onCalendarClick = { showMonthCalendarDialog = true },
                    onNotificationClick = onNavigateToNotifications,
                    hasUnreadNotifications = hasUnreadNotifications
                )
            }

            item {
                JournalDateSelector(
                    selectedDate = selectedDate,
                    onDateSelected = foodLogViewModel::selectDate
                )
            }

            item {
                JournalSummary(
                    calories = totalCalories,
                    calorieTarget = calorieTarget,
                    expense = totalExpense,
                    onAddManual = { showAddDialog = true }
                )
            }

            if (foods.isEmpty()) {
                item {
                    JournalEmptyState()
                }
            } else {
                MealType.entries.forEach { mealType ->
                    val meals = foodLogViewModel.foodsOf(mealType)

                    if (meals.isNotEmpty()) {
                        items(
                            items = meals,
                            key = { food -> "${mealType.name}_${food.id}" }
                        ) { food ->
                            JournalFoodCard(
                                food = food,
                                onManage = { selectedFood = food },
                                onCardClick = { onNavigateToDetail(food.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMonthCalendarDialog) {
        JournalMonthCalendarDialog(
            selectedDate = selectedDate,
            onDismiss = { showMonthCalendarDialog = false },
            onDateSelected = { pickedDate ->
                foodLogViewModel.selectDate(pickedDate)
                showMonthCalendarDialog = false
            }
        )
    }

    if (showAddDialog) {
        JournalAddFoodDialog(
            onDismiss = { showAddDialog = false },
            onSave = { mealType, name, calories, carbs, protein, fat, price, notes, isHomemade ->
                foodLogViewModel.saveFood(
                    FoodLog(
                        id = -1,
                        name = name,
                        mealType = mealType,
                        calories = calories,
                        carbs = carbs,
                        protein = protein,
                        fat = fat,
                        price = price,
                        notes = notes,
                        date = selectedDate,
                        imageRes = R.drawable.ic_launcher_foreground,
                        isHomemade = isHomemade
                    )
                )
                showAddDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("Log makanan ditambahkan")
                }
            }
        )
    }

    selectedFood?.let { food ->
        AlertDialog(
            onDismissRequest = { selectedFood = null },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Column {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.journalDarkGreen
                    )
                    Text(
                        text = "${displayMealName(food.mealType)} • ${formatJournalNumber(food.calories)} kcal • ${formatJournalRupiah(food.price)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.journalGray
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.journalMint.copy(alpha = 0.55f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                selectedFood = null
                                onNavigateToDetail(food.id)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.journalGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Lihat & Edit Detail",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.journalDarkGreen
                            )
                        }
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.journalActionRed.copy(alpha = 0.08f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                foodLogViewModel.deleteFood(food.id)
                                selectedFood = null
                                scope.launch {
                                    snackbarHostState.showSnackbar("Log makanan dihapus")
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.journalActionRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Hapus Catatan",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.journalActionRed
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { selectedFood = null }) {
                    Text(
                        text = "Tutup",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.journalGray
                    )
                }
            }
        )
    }
}

@Composable
private fun JournalHeader(
    selectedDate: LocalDate,
    onCalendarClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    hasUnreadNotifications: Boolean = false
) {
    val monthYearLabel = remember(selectedDate) {
        val localeId = Locale.forLanguageTag("id-ID")
        val month = selectedDate.month.getDisplayName(TextStyle.FULL, localeId)
        "$month ${selectedDate.year}"
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.logo_nutricent),
                contentDescription = "Logo NutriCent",
                contentScale = ContentScale.Fit,
                alignment = Alignment.CenterStart,
                modifier = Modifier
                    .height(55.dp)
                    .widthIn(max = 145.dp)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                com.nutricent.app.ui.components.NotificationBell(
                    hasUnread = hasUnreadNotifications,
                    onClick = onNotificationClick
                )
                ThemeSettingsMenu()
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Jurnal Harian",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.journalDarkGreen
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    text = "Lacak asupan nutrisi & pengeluaranmu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.journalSubtitle
                )
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.journalMint,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onCalendarClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pilih tanggal di kalender bulanan",
                        tint = MaterialTheme.colorScheme.journalGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = monthYearLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.journalDarkGreen
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalMonthCalendarDialog(
    selectedDate: LocalDate,
    onDismiss: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {
    var displayedMonth by remember(selectedDate) {
        mutableStateOf(YearMonth.from(selectedDate))
    }
    var isPickingMonthAndYear by remember { mutableStateOf(false) }
    var activeRange by remember(selectedDate) {
        mutableStateOf(yearRangeFor(selectedDate.year))
    }
    var rangeWindowCenterYear by remember(selectedDate) {
        mutableIntStateOf(selectedDate.year)
    }

    val visibleRangePresets = remember(rangeWindowCenterYear) {
        val current = yearRangeFor(rangeWindowCenterYear)
        val prev = previousYearRange(current)
        val next = nextYearRange(current)
        listOf(prev, current, next)
    }

    val today = remember { LocalDate.now() }
    val localeId = remember { Locale.forLanguageTag("id-ID") }
    val dayHeaders = remember { listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min") }

    val monthTitle = remember(displayedMonth) {
        val monthName = displayedMonth.month.getDisplayName(TextStyle.FULL, localeId)
        "$monthName ${displayedMonth.year}"
    }

    val calendarCells: List<LocalDate?> = remember(displayedMonth) {
        val firstDayOfMonth = displayedMonth.atDay(1)
        val leadingBlanks = firstDayOfMonth.dayOfWeek.value - 1
        val daysInMonth = displayedMonth.lengthOfMonth()

        buildList {
            repeat(leadingBlanks) { add(null) }
            for (day in 1..daysInMonth) {
                add(displayedMonth.atDay(day))
            }
            while (size % 7 != 0) {
                add(null)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (!isPickingMonthAndYear) {
                                activeRange = yearRangeFor(displayedMonth.year)
                                rangeWindowCenterYear = displayedMonth.year
                            }
                            isPickingMonthAndYear = !isPickingMonthAndYear
                        }
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.journalDarkGreen
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (isPickingMonthAndYear) {
                            Icons.Default.KeyboardArrowUp
                        } else {
                            Icons.Default.KeyboardArrowDown
                        },
                        contentDescription = "Pilih bulan dan tahun",
                        tint = MaterialTheme.colorScheme.journalGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (!isPickingMonthAndYear) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.journalMint)
                                .clickable {
                                    displayedMonth = displayedMonth.minusMonths(1)
                                    activeRange = yearRangeFor(displayedMonth.year)
                                    rangeWindowCenterYear = displayedMonth.year
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "‹",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.journalGreen
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.journalMint)
                                .clickable {
                                    displayedMonth = displayedMonth.plusMonths(1)
                                    activeRange = yearRangeFor(displayedMonth.year)
                                    rangeWindowCenterYear = displayedMonth.year
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "›",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.journalGreen
                            )
                        }
                    }
                }
            }
        },
        text = {
            if (isPickingMonthAndYear) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Rentang Tahun",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.journalDarkGreen
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.journalMint)
                                    .clickable {
                                        val prev = previousYearRange(activeRange)
                                        activeRange = prev
                                        rangeWindowCenterYear = prev.startYear
                                        val clampedYear = displayedMonth.year.coerceIn(
                                            prev.startYear,
                                            prev.endYear
                                        )
                                        displayedMonth = YearMonth.of(clampedYear, displayedMonth.month)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "‹",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.journalGreen
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.journalMint)
                                    .clickable {
                                        val next = nextYearRange(activeRange)
                                        activeRange = next
                                        rangeWindowCenterYear = next.startYear
                                        val clampedYear = displayedMonth.year.coerceIn(
                                            next.startYear,
                                            next.endYear
                                        )
                                        displayedMonth = YearMonth.of(clampedYear, displayedMonth.month)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "›",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.journalGreen
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        visibleRangePresets.forEach { range ->
                            val isRangeSelected = range == activeRange
                            FilterChip(
                                selected = isRangeSelected,
                                onClick = {
                                    activeRange = range
                                    val clampedYear = displayedMonth.year.coerceIn(
                                        range.startYear,
                                        range.endYear
                                    )
                                    displayedMonth = YearMonth.of(clampedYear, displayedMonth.month)
                                },
                                label = {
                                    Text(
                                        text = range.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isRangeSelected) {
                                            FontWeight.Bold
                                        } else {
                                            FontWeight.Medium
                                        }
                                    )
                                },
                                shape = MaterialTheme.shapes.small,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.journalGreen,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.journalDateBackground,
                                    labelColor = MaterialTheme.colorScheme.journalText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isRangeSelected,
                                    borderColor = MaterialTheme.colorScheme.journalBorder,
                                    selectedBorderColor = MaterialTheme.colorScheme.journalGreen
                                )
                            )
                        }
                    }

                    Text(
                        text = "Tahun (${activeRange.label})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.journalDarkGreen
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (activeRange.startYear..activeRange.endYear).forEach { year ->
                            val isYearSelected = displayedMonth.year == year
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isYearSelected) {
                                            MaterialTheme.colorScheme.journalGreen
                                        } else {
                                            MaterialTheme.colorScheme.journalDateBackground
                                        }
                                    )
                                    .clickable {
                                        displayedMonth = YearMonth.of(year, displayedMonth.month)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = year.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isYearSelected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = if (isYearSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.journalText
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Bulan",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.journalDarkGreen
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Month.entries.forEach { month ->
                            val isMonthSelected = displayedMonth.month == month
                            val shortMonth = month.getDisplayName(TextStyle.SHORT, localeId)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isMonthSelected) {
                                            MaterialTheme.colorScheme.journalGreen
                                        } else {
                                            MaterialTheme.colorScheme.journalDateBackground
                                        }
                                    )
                                    .clickable {
                                        displayedMonth = YearMonth.of(displayedMonth.year, month)
                                        isPickingMonthAndYear = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = shortMonth,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isMonthSelected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = if (isMonthSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.journalText
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        dayHeaders.forEach { label ->
                            Text(
                                text = label,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.journalGray
                            )
                        }
                    }

                    calendarCells.chunked(7).forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            week.forEach { date ->
                                if (date == null) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                    )
                                } else {
                                    val isSelected = date == selectedDate
                                    val isToday = date == today

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> MaterialTheme.colorScheme.journalGreen
                                                    isToday -> MaterialTheme.colorScheme.journalMint
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .then(
                                                if (isToday && !isSelected) {
                                                    Modifier.border(
                                                        1.dp,
                                                        MaterialTheme.colorScheme.journalGreen,
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable { onDateSelected(date) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = date.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isSelected || isToday) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                            color = when {
                                                isSelected -> MaterialTheme.colorScheme.onPrimary
                                                isToday -> MaterialTheme.colorScheme.journalDarkGreen
                                                else -> MaterialTheme.colorScheme.journalText
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val now = LocalDate.now()
                    displayedMonth = YearMonth.from(now)
                    activeRange = yearRangeFor(now.year)
                    rangeWindowCenterYear = now.year
                    isPickingMonthAndYear = false
                    onDateSelected(now)
                }
            ) {
                Text(
                    text = "Hari Ini",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.journalGreen
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (isPickingMonthAndYear) {
                        isPickingMonthAndYear = false
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(
                    text = if (isPickingMonthAndYear) "Kembali" else "Tutup",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.journalGray
                )
            }
        }
    )
}

@Composable
private fun JournalDateSelector(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit
) {
    val weekStart = selectedDate.minusDays(
        (selectedDate.dayOfWeek.value - 1).toLong()
    )
    val today = LocalDate.now()
    val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.journalMint)
                .clickable { onDateSelected(selectedDate.minusWeeks(1)) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "‹",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.journalGreen
            )
        }

        days.forEachIndexed { index, day ->
            val date = weekStart.plusDays(index.toLong())
            val chosen = date == selectedDate
            val isToday = date == today

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.medium)
                    .background(
                        if (chosen) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.journalDateBackground
                        }
                    )
                    .then(
                        if (isToday && !chosen) {
                            Modifier.border(
                                1.dp,
                                MaterialTheme.colorScheme.journalGreen,
                                MaterialTheme.shapes.medium
                            )
                        } else {
                            Modifier
                        }
                    )
                    .clickable { onDateSelected(date) }
                    .padding(vertical = 9.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (chosen || isToday) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (chosen) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.journalGray
                    }
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (chosen) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.journalText
                    }
                )

                Spacer(Modifier.height(4.dp))

                Box(
                    Modifier
                        .size(4.dp)
                        .background(
                            when {
                                chosen -> MaterialTheme.colorScheme.onPrimary
                                isToday -> MaterialTheme.colorScheme.journalGreen
                                else -> Color.Transparent
                            },
                            CircleShape
                        )
                )
            }
        }

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.journalMint)
                .clickable { onDateSelected(selectedDate.plusWeeks(1)) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "›",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.journalGreen
            )
        }
    }
}

@Composable
private fun JournalSummary(
    calories: Int,
    calorieTarget: Int,
    expense: Int,
    onAddManual: () -> Unit
) {
    val progress = (calories.toFloat() / calorieTarget.coerceAtLeast(1)).coerceIn(0f, 1f)
    val percentage = (progress * 100).toInt()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.journalBorder),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(MaterialTheme.colorScheme.journalMint, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.journalGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Total Kalori",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.journalGray
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatJournalNumber(calories),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.journalDarkGreen
                        )

                        Text(
                            text = " / ${formatJournalNumber(calorieTarget)} kcal",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.journalGray,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }
                }

                Box(
                    Modifier
                        .padding(horizontal = 12.dp)
                        .width(1.dp)
                        .height(54.dp)
                        .background(MaterialTheme.colorScheme.journalBorder)
                )

                Column(Modifier.weight(0.9f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .background(MaterialTheme.colorScheme.journalMint, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.journalGreen,
                                modifier = Modifier.size(15.dp)
                            )
                        }

                        Spacer(Modifier.width(8.dp))

                        Text(
                            text = "Pengeluaran",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.journalGray
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = formatJournalRupiah(expense),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.journalDarkGreen
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Progres Harian",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.journalGray
                )
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.journalGreen
                )
            }

            Spacer(Modifier.height(6.dp))

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(MaterialTheme.colorScheme.journalMint, CircleShape)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.journalGreen, CircleShape)
                )
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = onAddManual,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.journalGreen,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Tambah Catatan Manual",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun JournalFoodCard(
    food: FoodLog,
    onManage: () -> Unit,
    onCardClick: () -> Unit
) {
    var expanded by remember(food.id) { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.journalBorder),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(MaterialTheme.colorScheme.journalMint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = mealVectorIcon(food.mealType),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.journalGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(Modifier.width(10.dp))

                Text(
                    text = displayMealName(food.mealType),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.journalDarkGreen
                )

                Text(
                    text = "${formatJournalNumber(food.calories)} kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.journalGreen
                )

                Text(
                    text = " • ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.journalGray
                )

                Text(
                    text = formatJournalRupiah(food.price),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.journalDarkGreen
                )

                Spacer(Modifier.width(4.dp))

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.journalGray,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (expanded) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.journalBorder.copy(alpha = 0.6f))
                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onCardClick() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val remoteImage = food.imageUrl?.takeIf { it.isNotBlank() }
                    when {
                        remoteImage != null -> {
                            AsyncImage(
                                model = if (remoteImage.startsWith("http://") || remoteImage.startsWith("https://")) {
                                    remoteImage
                                } else {
                                    File(remoteImage)
                                },
                                contentDescription = food.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.journalMint)
                            )
                        }

                        food.imageRes != R.drawable.ic_launcher_foreground -> {
                            Image(
                                painter = painterResource(id = food.imageRes),
                                contentDescription = food.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(MaterialTheme.shapes.medium)
                            )
                        }

                        else -> {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.journalMint,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = mealVectorIcon(food.mealType),
                                        contentDescription = "Ikon ${displayMealName(food.mealType)}",
                                        tint = MaterialTheme.colorScheme.journalDarkGreen,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            text = food.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.journalText
                        )

                        Spacer(Modifier.height(3.dp))

                        Text(
                            text = food.notes.ifBlank { "Catatan konsumsi harian" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.journalGray,
                            maxLines = 1
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            JournalFoodTag("${formatJournalNumber(food.calories)} kcal")
                            JournalFoodTag(formatJournalRupiah(food.price))
                            if (food.isHomemade) {
                                JournalFoodTag("Homemade")
                            }
                        }
                    }

                    IconButton(
                        onClick = onManage,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Kelola",
                            tint = MaterialTheme.colorScheme.journalMenuIcon
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JournalFoodTag(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.journalMint,
                CircleShape
            )
            .padding(horizontal = 9.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.journalDarkGreen
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalAddFoodDialog(
    onDismiss: () -> Unit,
    onSave: (MealType, String, Int, Int, Int, Int, Int, String, Boolean) -> Unit
) {
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var isHomemade by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.journalGreen,
        focusedLabelColor = MaterialTheme.colorScheme.journalGreen,
        cursorColor = MaterialTheme.colorScheme.journalGreen
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(MaterialTheme.colorScheme.journalMint, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.journalGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Tambah Log Makanan",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.journalDarkGreen
                    )
                    Text(
                        text = "Catat asupan & pengeluaran harian",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.journalGray
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Waktu Makan",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.journalDarkGreen
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealType.entries.forEach { mealType ->
                        val selected = selectedMealType == mealType
                        FilterChip(
                            selected = selected,
                            onClick = { selectedMealType = mealType },
                            label = {
                                Text(
                                    text = displayMealName(mealType),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = MaterialTheme.shapes.small,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.journalGreen,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.journalDateBackground,
                                labelColor = MaterialTheme.colorScheme.journalText
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.journalBorder,
                                selectedBorderColor = MaterialTheme.colorScheme.journalGreen
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Makanan", style = MaterialTheme.typography.labelMedium) },
                    placeholder = { Text("Contoh: Nasi Ayam Bakar", style = MaterialTheme.typography.bodyMedium) },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it.filter(Char::isDigit) },
                        label = { Text("Kalori (kcal)", style = MaterialTheme.typography.labelSmall) },
                        placeholder = { Text("450", style = MaterialTheme.typography.bodyMedium) },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it.filter(Char::isDigit) },
                        label = { Text("Harga (Rp)", style = MaterialTheme.typography.labelSmall) },
                        placeholder = { Text("20000", style = MaterialTheme.typography.bodyMedium) },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter(Char::isDigit) },
                        label = { Text("Karbo (g)", style = MaterialTheme.typography.labelSmall) },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter(Char::isDigit) },
                        label = { Text("Protein (g)", style = MaterialTheme.typography.labelSmall) },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter(Char::isDigit) },
                        label = { Text("Lemak (g)", style = MaterialTheme.typography.labelSmall) },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.journalMint.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Masakan Rumah (Homemade)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.journalDarkGreen
                            )
                            Text(
                                text = if (isHomemade) "Masak sendiri" else "Beli di luar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.journalGray
                            )
                        }
                        Switch(
                            checked = isHomemade,
                            onCheckedChange = { isHomemade = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                checkedTrackColor = MaterialTheme.colorScheme.journalGreen
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan (Opsional)", style = MaterialTheme.typography.labelMedium) },
                    placeholder = { Text("Contoh: Tanpa sambal, porsi sedang", style = MaterialTheme.typography.bodyMedium) },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            selectedMealType,
                            name.trim(),
                            calories.toIntOrNull() ?: 0,
                            carbs.toIntOrNull() ?: 0,
                            protein.toIntOrNull() ?: 0,
                            fat.toIntOrNull() ?: 0,
                            price.toIntOrNull() ?: 0,
                            notes.trim(),
                            isHomemade
                        )
                    }
                },
                enabled = name.isNotBlank(),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.journalGreen,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Simpan",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.journalBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.journalGray
                )
            ) {
                Text("Batal", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
private fun JournalEmptyState() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.journalMint.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.journalBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.RestaurantMenu,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.journalGreen,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Belum ada catatan makanan",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.journalDarkGreen,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Tekan tombol + di bawah untuk scan makanan atau Tambah Catatan Manual di atas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.journalGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun displayMealName(mealType: MealType): String {
    return if (mealType == MealType.SNACK) {
        "Camilan"
    } else {
        mealType.label
    }
}

private fun mealVectorIcon(mealType: MealType): ImageVector {
    return when (mealType) {
        MealType.BREAKFAST -> Icons.Default.WbSunny
        MealType.LUNCH -> Icons.Default.LunchDining
        MealType.DINNER -> Icons.Default.NightsStay
        MealType.SNACK -> Icons.Default.Fastfood
    }
}

private fun formatJournalRupiah(amount: Int): String {
    return "Rp${formatJournalNumber(amount)}"
}

private fun formatJournalNumber(number: Int): String {
    return number.toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
}

@Preview(
    name = "NutriCent - Journal Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun JournalScreenPreview() {
    NutriCentTheme {
        val foodLogViewModel: FoodLogViewModel = viewModel()

        JournalScreen(
            foodLogViewModel = foodLogViewModel,
            onNavigateToHome = {},
            onNavigateToScanner = {},
            onNavigateToDetail = {}
        )
    }
}