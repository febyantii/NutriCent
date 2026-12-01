package com.nutricent.app.ui.screens.Analystics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nutricent.app.R
import com.nutricent.app.ui.components.AppBottomBar
import com.nutricent.app.ui.components.BottomTab
import com.nutricent.app.ui.components.ThemeSettingsMenu
import com.nutricent.app.ui.theme.NutriCentTheme
import com.nutricent.app.ui.theme.homeGreenSoft
import com.nutricent.app.ui.theme.homeGreenTrack
import com.nutricent.app.ui.theme.homeNotificationRed
import com.nutricent.app.ui.theme.homeTextSecondary
import com.nutricent.app.ui.theme.nutriBorderColor
import com.nutricent.app.ui.theme.nutriButtonGreen
import com.nutricent.app.ui.theme.nutriDarkGreen
import com.nutricent.app.util.formatRupiah
import com.nutricent.app.viewmodel.AnalyticsPeriod
import com.nutricent.app.viewmodel.AnalyticsUiState
import com.nutricent.app.viewmodel.AnalyticsViewModel
import com.nutricent.app.viewmodel.BudgetProjection
import com.nutricent.app.viewmodel.ChartPoint
import kotlinx.coroutines.launch
import kotlin.math.abs

@Composable
fun AnalyticsScreen(
    analyticsViewModel: AnalyticsViewModel,
    onNavigateToHome: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val state by analyticsViewModel.uiState.collectAsState()

    AnalyticsScreenContent(
        state = state,
        onPeriodSelected = analyticsViewModel::onPeriodSelected,
        onNavigateToHome = onNavigateToHome,
        onNavigateToJournal = onNavigateToJournal,
        onNavigateToScanner = onNavigateToScanner,
        onNavigateToProfile = onNavigateToProfile
    )
}

@Composable
private fun AnalyticsScreenContent(
    state: AnalyticsUiState,
    onPeriodSelected: (AnalyticsPeriod) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToJournal: () -> Unit,
    onNavigateToScanner: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val comingSoon: () -> Unit = {
        scope.launch {
            snackbarHostState.showSnackbar("Segera hadir")
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        bottomBar = {
            AppBottomBar(
                selected = BottomTab.ANALYTICS,
                onHomeClick = onNavigateToHome,
                onJournalClick = onNavigateToJournal,
                onScanClick = onNavigateToScanner,
                onAnalyticsClick = {},
                onProfileClick = onNavigateToProfile,
                onComingSoon = comingSoon
            )
        }
    ) { padding ->
        AnalyticsBody(
            modifier = Modifier.padding(padding),
            state = state,
            onPeriodSelected = onPeriodSelected,
            onNotificationClick = {
                scope.launch {
                    snackbarHostState.showSnackbar("Belum ada notifikasi baru")
                }
            }
        )
    }
}

@Composable
private fun AnalyticsBody(
    modifier: Modifier = Modifier,
    state: AnalyticsUiState,
    onPeriodSelected: (AnalyticsPeriod) -> Unit,
    onNotificationClick: () -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AnalyticsTopBar(onNotificationClick = onNotificationClick)

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = "Analitik",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.nutriDarkGreen
            )
            if (state.periodLabel.isNotBlank()) {
                Text(
                    text = state.periodLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.homeTextSecondary
                )
            }
        }

        PeriodSelector(selected = state.period, onSelected = onPeriodSelected)

        when {
            state.isLoading -> Box(
                Modifier.fillMaxWidth().height(240.dp),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator(color = scheme.nutriButtonGreen) }

            state.errorMessage != null -> Text(
                text = state.errorMessage.orEmpty(),
                color = scheme.error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(24.dp)
            )

            else -> {
                if (state.isEmpty) {
                    EmptyCard(state.period)
                } else {
                    SummaryRow(state)
                    ChartCard(
                        title = "Konsumsi Kalori",
                        points = state.calorieChart,
                        labelStep = state.labelStep,
                        barColor = scheme.nutriButtonGreen,
                        targetLine = if (state.period == AnalyticsPeriod.DAILY) null else state.calorieTarget,
                        valueText = { "${formatNumber(it)} kcal" }
                    )
                    ChartCard(
                        title = "Pengeluaran Makanan",
                        points = state.spendingChart,
                        labelStep = state.labelStep,
                        barColor = scheme.nutriDarkGreen.copy(alpha = 0.75f),
                        targetLine = null,
                        valueText = { formatRupiah(it) }
                    )
                }
                ProjectionCard(state.projection, state.projectionMessage)
            }
        }
    }
}

@Composable
private fun AnalyticsTopBar(onNotificationClick: () -> Unit) {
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
            modifier = Modifier
                .height(55.dp)
                .widthIn(max = 145.dp)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNotificationClick) {
                Box {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifikasi",
                        tint = scheme.nutriDarkGreen
                    )
                    Box(
                        Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(scheme.homeNotificationRed)
                            .align(Alignment.TopEnd)
                    )
                }
            }
            ThemeSettingsMenu()
        }
    }
}

@Composable
private fun PeriodSelector(selected: AnalyticsPeriod, onSelected: (AnalyticsPeriod) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(scheme.homeGreenSoft)
            .border(1.dp, scheme.nutriBorderColor, CircleShape)
            .padding(4.dp)
    ) {
        AnalyticsPeriod.entries.forEach { period ->
            val isSelected = period == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (isSelected) scheme.nutriButtonGreen else Color.Transparent)
                    .clickable { onSelected(period) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = period.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) scheme.onPrimary else scheme.nutriDarkGreen
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(state: AnalyticsUiState) {
    val calorieSubtitle = when {
        state.period == AnalyticsPeriod.DAILY ->
            state.calorieTarget?.let { "dari target ${formatNumber(it)} kcal" } ?: "Target belum diatur"
        else -> buildString {
            state.averageCaloriesPerDay?.let { append("Rata-rata ${formatNumber(it)} kcal/hari") }
            state.calorieTarget?.let { append("\nTarget ${formatNumber(it)} kcal/hari") }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Total Kalori",
            value = "${formatNumber(state.totalCalories)} kcal",
            subtitle = calorieSubtitle
        )
        StatCard(
            modifier = Modifier.weight(1f),
            title = "Rata-rata Pengeluaran",
            value = state.averageSpending?.let { formatRupiah(it) } ?: "-",
            subtitle = "${state.averageLabel}\nTotal ${formatRupiah(state.totalSpending)}"
        )
    }
}

@Composable
private fun StatCard(modifier: Modifier, title: String, value: String, subtitle: String) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = scheme.homeGreenSoft),
        border = BorderStroke(1.dp, scheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = scheme.homeTextSecondary)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = scheme.nutriDarkGreen
            )
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = scheme.homeTextSecondary)
        }
    }
}

@Composable
private fun ChartCard(
    title: String,
    points: List<ChartPoint>,
    labelStep: Int,
    barColor: Color,
    targetLine: Int?,
    valueText: (Int) -> String
) {
    val scheme = MaterialTheme.colorScheme
    val peak = points.filter { it.hasData }.maxByOrNull { it.value }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = scheme.homeGreenSoft),
        border = BorderStroke(1.dp, scheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.nutriDarkGreen
            )
            if (peak != null) {
                Text(
                    "Tertinggi: ${peak.label} (${valueText(peak.value)})",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.homeTextSecondary
                )
            }
            if (targetLine != null) {
                Text(
                    "Garis putus-putus = target ${formatNumber(targetLine)} kcal",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.homeTextSecondary
                )
            }
            Spacer(Modifier.height(12.dp))
            BarChart(
                points = points,
                labelStep = labelStep,
                barColor = barColor,
                highlightColor = scheme.nutriDarkGreen,
                emptyColor = scheme.homeGreenTrack,
                targetColor = scheme.error,
                targetLine = targetLine
            )
        }
    }
}

@Composable
private fun BarChart(
    points: List<ChartPoint>,
    labelStep: Int,
    barColor: Color,
    highlightColor: Color,
    emptyColor: Color,
    targetColor: Color,
    targetLine: Int?
) {
    val labelColor = MaterialTheme.colorScheme.homeTextSecondary

    val maxValue = maxOf(
        points.maxOfOrNull { it.value } ?: 0,
        targetLine ?: 0,
        1
    ).toFloat()

    val animatedHeights = points.map { point ->
        animateFloatAsState(
            targetValue = if (point.hasData) {
                point.value / maxValue
            } else {
                0f
            },
            animationSpec = tween(durationMillis = 450),
            label = "bar-${point.label}"
        )
    }

    Column {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            if (points.isEmpty()) return@Canvas

            val slot = size.width / points.size
            val barWidth = (slot * 0.62f).coerceAtMost(28.dp.toPx())
            val chartHeight = size.height
            val stub = 2.dp.toPx()

            points.forEachIndexed { index, point ->
                val animatedFraction = animatedHeights[index].value
                val barHeight = if (point.hasData) {
                    maxOf(animatedFraction * chartHeight, stub)
                } else {
                    stub
                }

                val color = when {
                    !point.hasData -> emptyColor
                    point.isHighlighted -> highlightColor
                    else -> barColor
                }

                drawRoundRect(
                    color = color,
                    topLeft = Offset(
                        x = index * slot + (slot - barWidth) / 2,
                        y = chartHeight - barHeight
                    ),
                    size = Size(width = barWidth, height = barHeight),
                    cornerRadius = CornerRadius(barWidth / 4)
                )
            }

            targetLine?.let { target ->
                val y = chartHeight - (target / maxValue) * chartHeight
                drawLine(
                    color = targetColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(Modifier.fillMaxWidth()) {
            points.forEachIndexed { index, point ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    if (index % labelStep.coerceAtLeast(1) == 0) {
                        Text(
                            text = point.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = labelColor,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.wrapContentWidth(unbounded = true)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectionCard(projection: BudgetProjection?, message: String?) {
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = scheme.homeGreenSoft),
        border = BorderStroke(1.dp, scheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "Proyeksi Budget Bulanan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.nutriDarkGreen
            )
            Spacer(Modifier.height(8.dp))

            if (projection == null) {
                Text(
                    text = message ?: "Data belum tersedia.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.homeTextSecondary
                )
                return@Column
            }

            val difference = projection.projectedTotal - projection.monthlyBudget
            val accent = if (projection.isOverBudget) scheme.error else scheme.nutriButtonGreen
            val safeDaysElapsed = projection.daysElapsed.coerceAtLeast(1)
            val dailyRunRate = projection.spentSoFar / safeDaysElapsed

            Text(
                text = "Perkiraan total bulan ini",
                style = MaterialTheme.typography.labelMedium,
                color = scheme.homeTextSecondary
            )
            Text(
                text = formatRupiah(projection.projectedTotal),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (projection.projectedTotal.toFloat() / projection.monthlyBudget).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = accent,
                trackColor = scheme.homeGreenTrack,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Terpakai ${formatRupiah(projection.spentSoFar)} dari budget ${formatRupiah(projection.monthlyBudget)} " +
                        "(hari ke-${projection.daysElapsed} dari ${projection.daysInMonth})",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.homeTextSecondary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (projection.isOverBudget) {
                    "Dengan pola sekarang, pengeluaran diperkirakan melebihi budget sebesar ${formatRupiah(abs(difference))}."
                } else {
                    "Dengan pola sekarang, budget masih aman. Perkiraan sisa ${formatRupiah(abs(difference))}."
                },
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = scheme.nutriDarkGreen
            )

            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(scheme.surface)
                    .border(1.dp, scheme.nutriBorderColor, MaterialTheme.shapes.medium)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = scheme.nutriButtonGreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Cara Perhitungan Prediksi",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.nutriDarkGreen
                    )
                }

                HorizontalDivider(color = scheme.nutriBorderColor.copy(alpha = 0.6f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rata-rata per hari berjalan",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.homeTextSecondary
                    )
                    Text(
                        text = "${formatRupiah(dailyRunRate)} / hari",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.nutriDarkGreen
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Rumus (${formatRupiah(dailyRunRate)} × ${projection.daysInMonth} hr)",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.homeTextSecondary
                    )
                    Text(
                        text = formatRupiah(projection.projectedTotal),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }

                if (projection.daysElapsed <= 3) {
                    Text(
                        text = "Catatan: Karena masih awal bulan (hari ke-${projection.daysElapsed}), estimasi dihitung dari rata-rata pengeluaran sejauh ini dan akan menyesuaikan otomatis setiap hari.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.homeTextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCard(period: AnalyticsPeriod) {
    val scheme = MaterialTheme.colorScheme
    val periodText = when (period) {
        AnalyticsPeriod.DAILY -> "hari ini"
        AnalyticsPeriod.WEEKLY -> "minggu ini"
        AnalyticsPeriod.MONTHLY -> "bulan ini"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(scheme.homeGreenSoft)
            .border(1.dp, scheme.nutriBorderColor, MaterialTheme.shapes.large)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(12.dp).clip(CircleShape).background(scheme.homeGreenTrack))
        Spacer(Modifier.height(12.dp))
        Text(
            "Belum ada data $periodText",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = scheme.nutriDarkGreen
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Catat makanan lewat tombol + di bawah, nanti grafik dan ringkasannya muncul di sini.",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.homeTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

private fun formatNumber(value: Int): String =
    value.toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()

@Preview(showBackground = true, widthDp = 390, heightDp = 1200)
@Composable
private fun AnalyticsWeeklyPreview() {
    val labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val kcal = listOf(1450, 1620, 0, 1380, 1520, 0, 0)
    val spend = listOf(42_000, 55_000, 0, 38_000, 61_000, 0, 0)
    val has = listOf(true, true, false, true, true, false, false)
    NutriCentTheme {
        AnalyticsBody(
            state = AnalyticsUiState(
                isLoading = false,
                period = AnalyticsPeriod.WEEKLY,
                periodLabel = "9 Nov - 15 Nov 2026",
                isEmpty = false,
                calorieTarget = 1600,
                totalCalories = 5970,
                averageCaloriesPerDay = 1492,
                totalSpending = 196_000,
                averageSpending = 49_000,
                averageLabel = "per hari tercatat",
                daysWithData = 4,
                calorieChart = labels.indices.map { ChartPoint(labels[it], kcal[it], has[it], it == 4) },
                spendingChart = labels.indices.map { ChartPoint(labels[it], spend[it], has[it], it == 4) },
                projection = BudgetProjection(1_200_000, 600_000, 1_125_000, false, 16, 30)
            ),
            onPeriodSelected = {}
        )
    }
}