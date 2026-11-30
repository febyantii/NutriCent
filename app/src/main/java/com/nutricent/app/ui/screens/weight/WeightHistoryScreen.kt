package com.nutricent.app.ui.screens.profile

import android.app.DatePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.CalendarToday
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
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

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
                        Icons.Default.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Riwayat Berat Badan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                    Text(
                        "Pantau perjalanan berat badanmu",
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
                        Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.nutriButtonGreen
                    )
                }
            }

            if (isLoading && logs.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 55.dp),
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
                            "Riwayat Catatan",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.nutriDarkGreen
                        )
                        Text(
                            "Catatan terbaru ditampilkan lebih dulu",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.homeTextSecondary
                        )
                    }
                    Text(
                        "${logs.size} catatan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.nutriButtonGreen
                    )
                }

                if (logs.isEmpty()) {
                    EmptyWeightHistoryCard(onAdd = { showAddDialog = true })
                } else {
                    logs.forEach { log ->
                        WeightLogItem(
                            log = log,
                            onEdit = { editingLog = log },
                            onDelete = { deletingLog = log }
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
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.nutriButtonGreen
                )
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(7.dp))
                Text("Tambah Berat Badan", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showAddDialog) {
        WeightLogDialog(
            title = "Tambah Catatan Berat",
            initialWeight = "",
            initialNotes = "",
            initialRecordedAt = System.currentTimeMillis(),
            isSaving = isSaving,
            errorMessage = errorMessage,
            onDismiss = { if (!isSaving) { showAddDialog = false; weightHistoryViewModel.clearMessages() } },
            onSave = { weight, notes, recordedAt ->
                weightHistoryViewModel.addWeightLog(weight, notes, recordedAt)
            }
        )
    }

    editingLog?.let { log ->
        WeightLogDialog(
            title = "Edit Catatan Berat",
            initialWeight = log.weight.toString(),
            initialNotes = log.notes,
            initialRecordedAt = log.recordedAt,
            isSaving = isSaving,
            errorMessage = errorMessage,
            onDismiss = { if (!isSaving) { editingLog = null; weightHistoryViewModel.clearMessages() } },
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
            title = { Text("Hapus catatan?") },
            text = { Text("Catatan berat ${log.weight} kg akan dihapus dari riwayat.") },
            confirmButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        weightHistoryViewModel.deleteWeightLog(log.id)
                        deletingLog = null
                    }
                ) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deletingLog = null }, enabled = !isSaving) {
                    Text("Batal")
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
        Text("BERAT BADAN TERAKHIR", fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.homeTextSecondary)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                latestWeight?.let { String.format(Locale.US, "%.1f", it) } ?: "--",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Spacer(Modifier.width(5.dp))
            Text("kg", fontSize = 13.sp, color = MaterialTheme.colorScheme.homeTextSecondary,
                modifier = Modifier.padding(bottom = 6.dp))
        }
        Text(dateText, fontSize = 10.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
        if (logs.size >= 2) {
            val change = logs.first().weight - logs.last().weight
            val label = when {
                abs(change) < 0.05 -> "Berat relatif stabil dibanding catatan pertama"
                change < 0 -> "Turun ${String.format(Locale.US, "%.1f", abs(change))} kg dari catatan pertama"
                else -> "Naik ${String.format(Locale.US, "%.1f", change)} kg dari catatan pertama"
            }
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.nutriButtonGreen)
        } else {
            Text("Tambahkan catatan secara berkala untuk melihat perkembanganmu.",
                fontSize = 11.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
        }
    }
}

@Composable
private fun WeightStatsRow(logs: List<WeightLogEntity>) {
    val change = if (logs.size >= 2) logs.first().weight - logs.last().weight else 0.0
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        WeightStatCard(
            title = "Perubahan",
            value = if (logs.size >= 2) "${if (change > 0) "+" else ""}${String.format(Locale.US, "%.1f", change)} kg" else "--",
            iconUp = change > 0,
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
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (iconUp == true) Icon(Icons.Default.TrendingUp, null, tint = MaterialTheme.colorScheme.nutriButtonGreen, modifier = Modifier.size(16.dp))
                else if (iconUp == false) Icon(Icons.Default.TrendingDown, null, tint = MaterialTheme.colorScheme.nutriButtonGreen, modifier = Modifier.size(16.dp))
                else Icon(Icons.Default.Scale, null, tint = MaterialTheme.colorScheme.nutriButtonGreen, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(title, fontSize = 10.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
            }
            Text(value, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.nutriDarkGreen)
        }
    }
}

@Composable
private fun WeightChartCard(logs: List<WeightLogEntity>) {
    val chronological = logs.sortedBy { it.recordedAt }
    WhiteWeightCard {
        Text("Grafik Perkembangan", fontSize = 14.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.nutriDarkGreen)
        Text("Perubahan berat badan dari waktu ke waktu", fontSize = 10.sp,
            color = MaterialTheme.colorScheme.homeTextSecondary)
        if (chronological.size < 2) {
            Box(
                modifier = Modifier.fillMaxWidth().height(135.dp)
                    .clip(RoundedCornerShape(13.dp)).background(MaterialTheme.colorScheme.homeGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Text("Tambahkan minimal 2 catatan\nuntuk melihat grafik perkembangan.",
                    fontSize = 11.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
            }
        } else {
            WeightLineChart(
                weights = chronological.map { it.weight },
                modifier = Modifier.fillMaxWidth().height(150.dp)
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatShortDate(chronological.first().recordedAt), fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary)
                Text(formatShortDate(chronological.last().recordedAt), fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary)
            }
        }
    }
}

@Composable
private fun WeightLineChart(weights: List<Double>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.nutriButtonGreen
    val gridColor = MaterialTheme.colorScheme.homeGreenTrack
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
            val x = if (weights.size == 1) left else left + (right - left) * index / (weights.size - 1)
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
            drawCircle(color = androidx.compose.ui.graphics.Color.White, radius = 1.8.dp.toPx(), center = point)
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
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.homeGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Scale, null, tint = MaterialTheme.colorScheme.nutriButtonGreen)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("${String.format(Locale.US, "%.1f", log.weight)} kg", fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.nutriDarkGreen)
                    Text(formatWeightDate(log.recordedAt), fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.homeTextSecondary)
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.nutriButtonGreen)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
            if (log.notes.isNotBlank()) {
                Text(log.notes, fontSize = 11.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
            }
        }
    }
}

@Composable
private fun EmptyWeightHistoryCard(onAdd: () -> Unit) {
    WhiteWeightCard {
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.nutriButtonGreen,
                    modifier = Modifier.size(34.dp))
                Text("Belum ada riwayat berat badan", fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.nutriDarkGreen, fontSize = 13.sp)
                Text("Mulai catat berat badanmu untuk memantau perkembangan.",
                    fontSize = 10.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
                FilledTonalButton(onClick = onAdd) { Text("Tambah Catatan") }
            }
        }
    }
}

@Composable
private fun WeightLogDialog(
    title: String,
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
    val calendar = remember(recordedAt) { Calendar.getInstance().apply { timeInMillis = recordedAt } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it; localError = null },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Berat badan (kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Catatan (opsional)") },
                    minLines = 2,
                    maxLines = 4
                )
                FilledTonalButton(
                    onClick = {
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val selected = Calendar.getInstance().apply {
                                    set(year, month, day, 12, 0, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }
                                recordedAt = selected.timeInMillis
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarToday, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(formatWeightDate(recordedAt))
                }
                (localError ?: errorMessage)?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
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
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.nutriButtonGreen)
            ) {
                if (isSaving) CircularProgressIndicator(Modifier.size(17.dp), strokeWidth = 2.dp)
                else Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Batal") }
        }
    )
}

@Composable
private fun WhiteWeightCard(content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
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
            containerColor = if (isError) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.homeGreenSoft
        )
    ) {
        Text(
            message,
            modifier = Modifier.padding(12.dp),
            fontSize = 11.sp,
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.nutriDarkGreen
        )
    }
}

private fun formatWeightDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(timestamp))

private fun formatShortDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM", Locale("id", "ID")).format(Date(timestamp))
