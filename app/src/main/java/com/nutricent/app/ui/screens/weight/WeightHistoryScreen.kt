package com.nutricent.app.ui.screens.profile

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.nutricent.app.data.local.entities.WeightLogEntity
import com.nutricent.app.ui.components.AppBottomBar
import com.nutricent.app.ui.components.BottomTab
import com.nutricent.app.ui.theme.homeGreenSoft
import com.nutricent.app.ui.theme.homeGreenTrack
import com.nutricent.app.ui.theme.homeTextSecondary
import com.nutricent.app.ui.theme.nutriBorderColor
import com.nutricent.app.ui.theme.nutriButtonGreen
import com.nutricent.app.ui.theme.nutriDarkGreen
import com.nutricent.app.ui.theme.nutriScreenBackground
import com.nutricent.app.viewmodel.WeightHistoryViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Weight history page. Semua operasi data tetap melalui WeightHistoryViewModel.
 * Menggunakan WeightLogEntity yang berisi id, weight, recordedAt, dan notes.
 */
@Composable
fun WeightHistoryScreen(
    weightHistoryViewModel: WeightHistoryViewModel,
    onBack: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToJournal: () -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onComingSoon: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val logs = weightHistoryViewModel.weightLogs.sortedByDescending { it.recordedAt }
    val isLoading = weightHistoryViewModel.isLoading
    val isSaving = weightHistoryViewModel.isSaving
    val errorMessage = weightHistoryViewModel.errorMessage
    val successMessage = weightHistoryViewModel.successMessage

    var showAddDialog by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<WeightLogEntity?>(null) }
    var deletingLog by remember { mutableStateOf<WeightLogEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(weightHistoryViewModel) {
        weightHistoryViewModel.onUserAuthenticated()
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            showAddDialog = false
            editingLog = null
            snackbarHostState.showSnackbar(successMessage)
            weightHistoryViewModel.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.nutriScreenBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AppBottomBar(
                selected = BottomTab.PROFILE,
                onHomeClick = onNavigateToHome,
                onJournalClick = onNavigateToJournal,
                onScanClick = onNavigateToScanner,
                onAnalyticsClick = onNavigateToAnalytics,
                onComingSoon = {
                    onComingSoon()
                    scope.launch { snackbarHostState.showSnackbar("Segera Hadir") }
                },
                onProfileClick = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Riwayat Berat Badan",
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                    Text(
                        text = "Pantau perjalanan berat badanmu",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.homeTextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.homeGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.nutriButtonGreen
                    )
                }
            }

            if (isLoading && logs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 55.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.nutriButtonGreen)
                }
            } else {
                WeightSummaryCard(logs = logs)
                WeightStatsRow(logs = logs)
                WeightChartCard(logs = logs)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Riwayat Catatan",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.nutriDarkGreen
                        )
                        Text(
                            text = "Catatan terbaru ditampilkan lebih dulu",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.homeTextSecondary
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.homeGreenSoft
                    ) {
                        Text(
                            text = "${logs.size} catatan",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.nutriButtonGreen
                        )
                    }
                }

                if (logs.isEmpty()) {
                    EmptyWeightHistoryCard(onAdd = { showAddDialog = true })
                } else {
                    logs.forEach { log ->
                        WeightLogItem(
                            log = log,
                            onEdit = {
                                weightHistoryViewModel.clearMessages()
                                editingLog = log
                            },
                            onDelete = {
                                weightHistoryViewModel.clearMessages()
                                deletingLog = log
                            }
                        )
                    }
                }
            }

            errorMessage?.let { MessageCard(message = it, isError = true) }

            Button(
                onClick = {
                    weightHistoryViewModel.clearMessages()
                    showAddDialog = true
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.nutriButtonGreen,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "Tambah Berat Badan",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showAddDialog) {
        WeightLogDialog(
            title = "Tambah Catatan Berat",
            subtitle = "Catat berat badan dan waktu penimbangan",
            initialWeight = "",
            initialNotes = "",
            initialRecordedAt = System.currentTimeMillis(),
            isSaving = isSaving,
            errorMessage = errorMessage,
            onDismiss = {
                if (!isSaving) {
                    showAddDialog = false
                    weightHistoryViewModel.clearMessages()
                }
            },
            onSave = { weight, notes, recordedAt ->
                weightHistoryViewModel.addWeightLog(weight, notes, recordedAt)
            }
        )
    }

    editingLog?.let { log ->
        WeightLogDialog(
            title = "Edit Catatan Berat",
            subtitle = "Perbarui nilai berat, catatan, atau tanggal",
            initialWeight = formatWeightValue(log.weight),
            initialNotes = log.notes,
            initialRecordedAt = log.recordedAt,
            isSaving = isSaving,
            errorMessage = errorMessage,
            onDismiss = {
                if (!isSaving) {
                    editingLog = null
                    weightHistoryViewModel.clearMessages()
                }
            },
            onSave = { weight, notes, recordedAt ->
                weightHistoryViewModel.updateWeightLog(
                    id = log.id,
                    weight = weight,
                    notes = notes,
                    recordedAt = recordedAt
                )
            }
        )
    }

    deletingLog?.let { log ->
        AlertDialog(
            onDismissRequest = { if (!isSaving) deletingLog = null },
            shape = RoundedCornerShape(22.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Hapus catatan?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )
            },
            text = {
                Text(
                    text = "Catatan berat ${formatWeightValue(log.weight)} kg akan dihapus dari riwayat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
            },
            confirmButton = {
                Button(
                    enabled = !isSaving,
                    onClick = {
                        weightHistoryViewModel.deleteWeightLog(log.id)
                        deletingLog = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Hapus", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { deletingLog = null },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor)
                ) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.homeTextSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun WeightSummaryCard(logs: List<WeightLogEntity>) {
    val latest = logs.firstOrNull()
    val latestWeight = latest?.weight
    val dateText = latest?.let { formatWeightDate(it.recordedAt) } ?: "Belum ada catatan"

    WhiteWeightCard {
        Text(
            text = "BERAT BADAN TERAKHIR",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = latestWeight?.let { formatWeightValue(it) } ?: "--",
                style = MaterialTheme.typography.headlineLarge,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = "kg",
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.homeTextSecondary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        Text(
            text = dateText,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )
        if (logs.size >= 2) {
            val change = logs.first().weight - logs.last().weight
            val label = when {
                abs(change) < 0.05 -> "Berat relatif stabil dibanding catatan pertama"
                change < 0 -> "Turun ${formatWeightValue(abs(change))} kg dari catatan pertama"
                else -> "Naik ${formatWeightValue(change)} kg dari catatan pertama"
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.nutriButtonGreen
            )
        } else {
            Text(
                text = "Tambahkan catatan secara berkala untuk melihat perkembanganmu.",
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.homeTextSecondary
            )
        }
    }
}

@Composable
private fun WeightStatsRow(logs: List<WeightLogEntity>) {
    val change = if (logs.size >= 2) logs.first().weight - logs.last().weight else 0.0
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WeightStatCard(
            title = "Perubahan",
            value = if (logs.size >= 2) {
                "${if (change > 0) "+" else ""}${formatWeightValue(change)} kg"
            } else {
                "--"
            },
            iconUp = if (logs.size >= 2) change > 0 else null,
            modifier = Modifier.weight(1f)
        )
        WeightStatCard(
            title = "Total catatan",
            value = logs.size.toString(),
            iconUp = null,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun WeightStatCard(
    title: String,
    value: String,
    iconUp: Boolean?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (iconUp) {
                    true -> Icons.Default.TrendingUp
                    false -> Icons.Default.TrendingDown
                    null -> Icons.Default.Scale
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.nutriButtonGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
        }
    }
}

@Composable
private fun WeightChartCard(logs: List<WeightLogEntity>) {
    val chronological = logs.sortedBy { it.recordedAt }
    WhiteWeightCard {
        Text(
            text = "Grafik Perkembangan",
            style = MaterialTheme.typography.titleSmall,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )
        Text(
            text = "Perubahan berat badan dari waktu ke waktu",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )
        if (chronological.size < 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(135.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.homeGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tambahkan minimal 2 catatan\nuntuk melihat grafik perkembangan.",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
            }
        } else {
            WeightLineChart(
                weights = chronological.map { it.weight },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatShortDate(chronological.first().recordedAt),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
                Text(
                    text = formatShortDate(chronological.last().recordedAt),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
            }
        }
    }
}

@Composable
private fun WeightLineChart(weights: List<Double>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.nutriButtonGreen
    val gridColor = MaterialTheme.colorScheme.homeGreenTrack
    val pointCenterColor = MaterialTheme.colorScheme.surface

    Canvas(modifier = modifier.padding(horizontal = 5.dp, vertical = 8.dp)) {
        val minValue = (weights.minOrNull() ?: 0.0) - 1.0
        val maxValue = (weights.maxOrNull() ?: 1.0) + 1.0
        val range = (maxValue - minValue).coerceAtLeast(1.0)
        val left = 12f
        val right = size.width - 12f
        val top = 12f
        val bottom = size.height - 12f

        repeat(4) { index ->
            val y = top + (bottom - top) * index / 3f
            drawLine(gridColor, Offset(left, y), Offset(right, y), strokeWidth = 1.dp.toPx())
        }

        val points = weights.mapIndexed { index, weight ->
            val x = if (weights.size == 1) {
                left
            } else {
                left + (right - left) * index / (weights.size - 1)
            }
            val y = bottom - (((weight - minValue) / range).toFloat() * (bottom - top))
            Offset(x, y)
        }

        if (points.size >= 2) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(path, lineColor, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }

        points.forEach { point ->
            drawCircle(color = lineColor, radius = 4.dp.toPx(), center = point)
            drawCircle(color = pointCenterColor, radius = 1.8.dp.toPx(), center = point)
        }
    }
}

@Composable
private fun WeightLogItem(
    log: WeightLogEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.homeGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Scale,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.nutriButtonGreen
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "${formatWeightValue(log.weight)} kg",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                    Text(
                        text = formatWeightDate(log.recordedAt),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.homeTextSecondary
                    )
                }
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = MaterialTheme.colorScheme.nutriButtonGreen
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (log.notes.isNotBlank()) {
                Text(
                    text = log.notes,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
            }
        }
    }
}

@Composable
private fun EmptyWeightHistoryCard(onAdd: () -> Unit) {
    WhiteWeightCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.nutriButtonGreen,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = "Belum ada riwayat berat badan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.nutriDarkGreen,
                    fontSize = 13.sp
                )
                Text(
                    text = "Mulai catat berat badanmu untuk memantau perkembangan.",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.homeGreenSoft,
                        contentColor = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                ) {
                    Text("Tambah Catatan", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun WeightLogDialog(
    title: String,
    subtitle: String,
    initialWeight: String,
    initialNotes: String,
    initialRecordedAt: Long,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (Double, String, Long) -> Unit
) {
    var weightText by remember(title, initialWeight, initialRecordedAt) { mutableStateOf(initialWeight) }
    var notes by remember(title, initialNotes, initialRecordedAt) { mutableStateOf(initialNotes) }
    var recordedAt by remember(title, initialRecordedAt) { mutableStateOf(initialRecordedAt) }
    var localError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val calendar = remember(recordedAt) {
        Calendar.getInstance().apply { timeInMillis = recordedAt }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.nutriButtonGreen,
        unfocusedBorderColor = MaterialTheme.colorScheme.nutriBorderColor,
        focusedLabelColor = MaterialTheme.colorScheme.nutriButtonGreen,
        unfocusedLabelColor = MaterialTheme.colorScheme.homeTextSecondary,
        cursorColor = MaterialTheme.colorScheme.nutriButtonGreen,
        focusedTextColor = MaterialTheme.colorScheme.nutriDarkGreen,
        unfocusedTextColor = MaterialTheme.colorScheme.nutriDarkGreen,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.homeGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Scale,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.nutriButtonGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.homeTextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        weightText = it
                        localError = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Berat badan", style = MaterialTheme.typography.bodySmall) },
                    placeholder = { Text("Contoh: 45.5", style = MaterialTheme.typography.bodyMedium) },
                    suffix = {
                        Text(
                            text = "kg",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.homeTextSecondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Catatan (opsional)", style = MaterialTheme.typography.bodySmall) },
                    placeholder = { Text("Tulis catatan singkat...", style = MaterialTheme.typography.bodyMedium) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors
                )

                Surface(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val selected = Calendar.getInstance().apply {
                                    timeInMillis = recordedAt
                                    set(Calendar.YEAR, year)
                                    set(Calendar.MONTH, month)
                                    set(Calendar.DAY_OF_MONTH, day)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                recordedAt = selected.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.homeGreenSoft.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tanggal Catatan",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.homeTextSecondary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = formatWeightDate(recordedAt),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.nutriDarkGreen
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Pilih tanggal",
                            tint = MaterialTheme.colorScheme.nutriButtonGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                (localError ?: errorMessage)?.let { message ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = message,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 11.sp
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.nutriBorderColor)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor)
                    ) {
                        Text(
                            text = "Batal",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.homeTextSecondary
                        )
                    }

                    Button(
                        enabled = !isSaving,
                        onClick = {
                            val parsed = weightText.trim().replace(',', '.').toDoubleOrNull()
                            if (parsed == null || !parsed.isFinite() || parsed !in 20.0..400.0) {
                                localError = "Masukkan berat badan yang valid (20–400 kg)."
                            } else {
                                localError = null
                                onSave(parsed, notes, recordedAt)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.nutriButtonGreen,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Simpan", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {}
    )
}

@Composable
private fun WhiteWeightCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            content = content
        )
    }
}

@Composable
private fun MessageCard(message: String, isError: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.homeGreenSoft
            }
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            fontSize = 11.sp,
            color = if (isError) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.nutriDarkGreen
            }
        )
    }
}

private fun formatWeightValue(weight: Double): String =
    String.format(Locale.US, "%.1f", weight)

private fun formatWeightDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(timestamp))

private fun formatShortDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM", Locale("id", "ID")).format(Date(timestamp))