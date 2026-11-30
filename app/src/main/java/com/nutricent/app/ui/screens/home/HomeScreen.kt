package com.nutricent.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nutricent.app.R
import com.nutricent.app.model.MealType
import com.nutricent.app.ui.components.AppBottomBar
import com.nutricent.app.ui.components.BottomTab
import com.nutricent.app.ui.theme.NutriCentTheme
import com.nutricent.app.ui.theme.breakfastBackground
import com.nutricent.app.ui.theme.breakfastBorder
import com.nutricent.app.ui.theme.breakfastChip
import com.nutricent.app.ui.theme.dinnerBackground
import com.nutricent.app.ui.theme.dinnerBorder
import com.nutricent.app.ui.theme.dinnerChip
import com.nutricent.app.ui.theme.homeGreenSoft
import com.nutricent.app.ui.theme.homeGreenTrack
import com.nutricent.app.ui.theme.homeNotificationRed
import com.nutricent.app.ui.theme.homeRecommendationYellow
import com.nutricent.app.ui.theme.homeTextSecondary
import com.nutricent.app.ui.theme.lunchBackground
import com.nutricent.app.ui.theme.lunchBorder
import com.nutricent.app.ui.theme.lunchChip
import com.nutricent.app.ui.theme.nutriBorderColor
import com.nutricent.app.ui.theme.nutriButtonGreen
import com.nutricent.app.ui.theme.nutriDarkGreen
import com.nutricent.app.ui.theme.snackBackground
import com.nutricent.app.ui.theme.snackBorder
import com.nutricent.app.ui.theme.snackChip
import com.nutricent.app.util.formatRupiah
import com.nutricent.app.viewmodel.HomeUiState
import com.nutricent.app.viewmodel.HomeViewModel
import com.nutricent.app.viewmodel.MealSummary
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

// =====================================================
// ENTRY POINT (dipanggil dari AppNavHost)
// =====================================================

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    onNavigateToJournal: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAnalytics: () -> Unit = {}
) {
    val state by homeViewModel.uiState.collectAsState()

    HomeScreenContent(
        state = state,
        onNavigateToJournal = onNavigateToJournal,
        onNavigateToScanner = onNavigateToScanner,
        onNavigateToDetail = onNavigateToDetail,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToAnalytics = onNavigateToAnalytics
    )
}

@Composable
private fun HomeScreenContent(
    state: HomeUiState,
    onNavigateToJournal: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAnalytics: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val comingSoon: () -> Unit = {
        scope.launch { snackbarHostState.showSnackbar("Segera hadir") }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AppBottomBar(
                selected = BottomTab.HOME,
                onHomeClick = {},
                onJournalClick = onNavigateToJournal,
                onScanClick = onNavigateToScanner,
                onComingSoon = comingSoon,
                onAnalyticsClick = onNavigateToAnalytics,
                onProfileClick = onNavigateToProfile
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(
                Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.nutriButtonGreen)
            }

            state.errorMessage != null -> Box(
                Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }

            else -> HomeBody(
                modifier = Modifier.padding(padding),
                state = state,
                onKaloriClick = onNavigateToJournal,
                onBudgetClick = comingSoon,
                onNotificationClick = comingSoon,
                onSettingsClick = comingSoon,
                onSeeAll = onNavigateToJournal,
                onScan = onNavigateToScanner
            )
        }
    }
}

// =====================================================
// ISI HOME (tanpa ViewModel, supaya bisa di-Preview)
// =====================================================

@Composable
private fun HomeBody(
    modifier: Modifier = Modifier,
    state: HomeUiState,
    onKaloriClick: () -> Unit,
    onBudgetClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSeeAll: () -> Unit,
    onScan: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HomeTopBar(onNotificationClick, onSettingsClick)
        GreetingRow(state.userName, state.dateLabel)

        if (!state.hasProfile) {
            InfoCard("Profil belum lengkap. Atur target kalori dan budget supaya ringkasan Home bisa dihitung.")
        }

        KaloriCard(
            consumed = state.consumedCalories,
            target = state.calorieTarget,
            remaining = state.remainingCalories,
            onClick = onKaloriClick
        )
        BudgetCard(
            todaySpending = state.todaySpending,
            monthlyBudget = state.monthlyBudget,
            monthSpending = state.monthSpending,
            remaining = state.remainingBudget,
            onClick = onBudgetClick
        )
        MenuHariIniSection(
            meals = state.meals,
            hasFoodToday = state.hasFoodToday,
            onSeeAll = onSeeAll,
            onScan = onScan
        )
        RekomendasiSection(state.recommendation)
    }
}

// =====================================================
// TOP BAR & GREETING
// =====================================================

@Composable
private fun HomeTopBar(onNotificationClick: () -> Unit, onSettingsClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            painter = painterResource(R.drawable.logo_nutricent),
            contentDescription = "Logo NutriCent",
            contentScale = ContentScale.Fit,
            alignment = Alignment.CenterStart,
            modifier = Modifier.height(32.dp).widthIn(max = 150.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNotificationClick) {
                Box {
                    Icon(Icons.Default.Notifications, "Notifikasi", tint = scheme.nutriDarkGreen)
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(scheme.homeNotificationRed)
                            .align(Alignment.TopEnd)
                    )
                }
            }
            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Default.Settings, "Pengaturan", tint = scheme.nutriDarkGreen)
            }
        }
    }
}

@Composable
private fun GreetingRow(userName: String, dateLabel: String) {
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape).background(scheme.homeGreenTrack),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.firstOrNull()?.uppercase() ?: "N",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.nutriDarkGreen
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                text = if (userName.isBlank()) "Hai!" else "Hai, $userName!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = scheme.nutriDarkGreen
            )
            if (dateLabel.isNotBlank()) {
                Text(dateLabel, style = MaterialTheme.typography.bodySmall, color = scheme.homeTextSecondary)
            }
            Text(
                "Yuk, jaga kesehatan dan keuanganmu hari ini!",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.homeTextSecondary
            )
        }
    }
}

// =====================================================
// CARD DASAR
// =====================================================

@Composable
private fun SoftCard(onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = scheme.homeGreenSoft),
        border = BorderStroke(1.dp, scheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
private fun CardHeader(title: String, icon: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(scheme.homeGreenTrack),
            contentAlignment = Alignment.Center
        ) { icon() }
        Spacer(Modifier.width(8.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = scheme.nutriDarkGreen,
            modifier = Modifier.weight(1f)
        )
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
            tint = scheme.homeTextSecondary, modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun InfoCard(message: String) {
    val scheme = MaterialTheme.colorScheme
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = scheme.nutriDarkGreen,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(scheme.homeRecommendationYellow)
            .padding(12.dp)
    )
}

// =====================================================
// KALORI
// =====================================================

@Composable
private fun KaloriCard(consumed: Int, target: Int?, remaining: Int?, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val progress = if (target != null && target > 0) (consumed.toFloat() / target).coerceIn(0f, 1f) else 0f
    val percent = if (target != null && target > 0) consumed * 100 / target else null

    SoftCard(onClick = onClick) {
        CardHeader("Kalori") {
            Icon(Icons.Default.Eco, null, tint = scheme.nutriButtonGreen, modifier = Modifier.size(14.dp))
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgress(progress, 88.dp, 10.dp, scheme.homeGreenTrack, scheme.nutriButtonGreen)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (percent != null) "$percent% terpenuhi" else "Target belum diatur",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.nutriDarkGreen
                )
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        formatNumber(consumed),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.nutriDarkGreen
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (target != null) "/ ${formatNumber(target)} kcal" else "kcal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.nutriDarkGreen,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                LegendDot(scheme.nutriButtonGreen, "${formatNumber(consumed)} kcal", "dikonsumsi")
                if (remaining != null) {
                    Spacer(Modifier.height(2.dp))
                    if (remaining >= 0) {
                        LegendDot(scheme.homeGreenTrack, "${formatNumber(remaining)} kcal", "sisa")
                    } else {
                        LegendDot(scheme.error, "${formatNumber(abs(remaining))} kcal", "melebihi target")
                    }
                }
            }
        }
    }
}

@Composable
private fun CircularProgress(progress: Float, size: Dp, stroke: Dp, trackColor: Color, color: Color) {
    Canvas(Modifier.size(size)) {
        val strokePx = stroke.toPx()
        val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
        val topLeft = Offset(strokePx / 2, strokePx / 2)
        drawArc(trackColor, 0f, 360f, false, topLeft, arcSize, style = Stroke(strokePx))
        drawArc(
            color, -90f, 360f * progress, false, topLeft, arcSize,
            style = Stroke(strokePx, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun LegendDot(color: Color, value: String, label: String) {
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(6.dp))
        Text(value, style = MaterialTheme.typography.labelSmall, color = scheme.nutriDarkGreen)
        Spacer(Modifier.width(3.dp))
        Text("($label)", style = MaterialTheme.typography.labelSmall, color = scheme.homeTextSecondary)
    }
}

// =====================================================
// BUDGET
// =====================================================

@Composable
private fun BudgetCard(
    todaySpending: Int,
    monthlyBudget: Int?,
    monthSpending: Int,
    remaining: Int?,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    SoftCard(onClick = onClick) {
        CardHeader("Budget") {
            Text(
                "Rp",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.nutriButtonGreen
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            formatRupiah(todaySpending),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = scheme.nutriDarkGreen
        )
        Text("pengeluaran hari ini", style = MaterialTheme.typography.bodySmall, color = scheme.homeTextSecondary)
        Spacer(Modifier.height(8.dp))

        if (monthlyBudget != null && remaining != null) {
            val progress = (monthSpending.toFloat() / monthlyBudget).coerceIn(0f, 1f)
            val percent = monthSpending * 100 / monthlyBudget
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(50)),
                color = if (remaining < 0) scheme.error else scheme.nutriButtonGreen,
                trackColor = scheme.homeGreenTrack,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "$percent% terpakai bulan ini",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.nutriDarkGreen
                )
                Text(
                    text = if (remaining >= 0) "Sisa ${formatRupiah(remaining)}"
                    else "Melebihi ${formatRupiah(abs(remaining))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (remaining < 0) scheme.error else scheme.homeTextSecondary
                )
            }
        } else {
            Text(
                "Budget bulanan belum diatur.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.homeTextSecondary
            )
        }
    }
}

// =====================================================
// MENU HARI INI (ringkasan makanan yang sudah dicatat hari ini)
// =====================================================

private data class MealPalette(val label: String, val background: Color, val border: Color, val chip: Color)

@Composable
private fun MealType.palette(): MealPalette {
    val c = MaterialTheme.colorScheme
    return when (this) {
        MealType.BREAKFAST -> MealPalette("Breakfast", c.breakfastBackground, c.breakfastBorder, c.breakfastChip)
        MealType.LUNCH -> MealPalette("Lunch", c.lunchBackground, c.lunchBorder, c.lunchChip)
        MealType.DINNER -> MealPalette("Dinner", c.dinnerBackground, c.dinnerBorder, c.dinnerChip)
        else -> MealPalette("Snack", c.snackBackground, c.snackBorder, c.snackChip)
    }
}

@Composable
private fun MenuHariIniSection(
    meals: List<MealSummary>,
    hasFoodToday: Boolean,
    onSeeAll: () -> Unit,
    onScan: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(24.dp).clip(CircleShape).background(scheme.homeGreenTrack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Restaurant, null, tint = scheme.nutriButtonGreen, modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    "Menu Hari Ini",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = scheme.nutriDarkGreen
                )
            }
            TextButton(onClick = onSeeAll, contentPadding = PaddingValues(0.dp)) {
                Text("Lihat Semua", style = MaterialTheme.typography.labelMedium, color = scheme.nutriDarkGreen)
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                    tint = scheme.nutriDarkGreen, modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(meals) { meal -> MealCard(meal, onClick = onSeeAll, onScan = onScan) }
        }
        if (!hasFoodToday) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Belum ada makanan yang dicatat hari ini. Tekan tombol kamera untuk menambah.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.homeTextSecondary
            )
        }
    }
}

@Composable
private fun MealCard(meal: MealSummary, onClick: () -> Unit, onScan: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val palette = meal.mealType.palette()
    val foodLabel = when (meal.foodNames.size) {
        0 -> "Belum ada"
        1 -> meal.foodNames.first()
        else -> "${meal.foodNames.first()} +${meal.foodNames.size - 1}"
    }

    Column(
        modifier = Modifier
            .width(100.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(palette.background)
            .border(1.dp, palette.border, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Foto makanan: Entity hanya punya imageUrl, jadi sementara pakai ikon.
        // Kalau project sudah memakai Coil, ganti dengan AsyncImage(imageUrl).
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(scheme.background.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Restaurant, null, tint = scheme.nutriDarkGreen.copy(alpha = 0.6f))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            palette.label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = scheme.nutriDarkGreen,
            maxLines = 1
        )
        Text(
            foodLabel,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.homeTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "${formatNumber(meal.calories)} kcal",
            style = MaterialTheme.typography.labelSmall,
            color = scheme.nutriDarkGreen,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(palette.chip)
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
        Spacer(Modifier.height(8.dp))
        FilledIconButton(
            onClick = onScan,
            modifier = Modifier.size(28.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = scheme.nutriButtonGreen)
        ) {
            Icon(Icons.Default.CameraAlt, "Scan", tint = scheme.onPrimary, modifier = Modifier.size(14.dp))
        }
    }
}

// =====================================================
// REKOMENDASI
// =====================================================

@Composable
private fun RekomendasiSection(text: String) {
    val scheme = MaterialTheme.colorScheme
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(scheme.homeRecommendationYellow),
                contentAlignment = Alignment.Center
            ) { Text("💡", style = MaterialTheme.typography.labelSmall) }
            Spacer(Modifier.width(8.dp))
            Text(
                "Rekomendasi Hari Ini",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.nutriDarkGreen
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(scheme.homeGreenSoft)
                    .border(1.dp, scheme.nutriBorderColor, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(scheme.homeGreenTrack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Eco, null, tint = scheme.nutriButtonGreen, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.nutriDarkGreen,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Image(
                painter = painterResource(R.drawable.maskot_nutricent),
                contentDescription = "Centy",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(72.dp)
            )
        }
    }
}

// =====================================================
// HELPER
// =====================================================

private fun formatNumber(value: Int): String =
    NumberFormat.getNumberInstance(Locale.US).format(value)

// =====================================================
// PREVIEW (data contoh hanya untuk preview)
// =====================================================

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun HomeBodyPreview() {
    NutriCentTheme {
        HomeBody(
            state = HomeUiState(
                isLoading = false,
                dateLabel = "Jumat, 20 November 2026",
                hasProfile = true,
                userName = "Feby",
                consumedCalories = 1100,
                calorieTarget = 1500,
                remainingCalories = 400,
                todaySpending = 26_000,
                monthlyBudget = 1_200_000,
                monthSpending = 780_000,
                remainingBudget = 420_000,
                meals = listOf(
                    MealSummary(MealType.BREAKFAST, listOf("Oatmeal Pisang"), 350),
                    MealSummary(MealType.LUNCH, listOf("Nasi Ayam Bakar", "Es Teh"), 520),
                    MealSummary(MealType.DINNER, listOf("Gado-gado"), 230),
                    MealSummary(MealType.SNACK, emptyList(), 0)
                ),
                totalFoodCount = 4,
                recommendation = "Jaga asupan protein kamu! Bisa bantu kenyang lebih lama dan menjaga massa otot."
            ),
            onKaloriClick = {}, onBudgetClick = {}, onNotificationClick = {},
            onSettingsClick = {}, onSeeAll = {}, onScan = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun HomeBodyEmptyPreview() {
    NutriCentTheme {
        HomeBody(
            state = HomeUiState(
                isLoading = false,
                dateLabel = "Jumat, 20 November 2026",
                meals = listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER, MealType.SNACK)
                    .map { MealSummary(it, emptyList(), 0) },
                recommendation = "Atur target kalori di profil kamu supaya pemantauan asupan lebih akurat."
            ),
            onKaloriClick = {}, onBudgetClick = {}, onNotificationClick = {},
            onSettingsClick = {}, onSeeAll = {}, onScan = {}
        )
    }
}