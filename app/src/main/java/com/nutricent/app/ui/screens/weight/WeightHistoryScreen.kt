package com.nutricent.app.ui.screens.weight

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutricent.app.data.local.entities.WeightLogEntity
import com.nutricent.app.viewmodel.WeightHistoryViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun WeightHistoryScreen(
    weightHistoryViewModel: WeightHistoryViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logs = weightHistoryViewModel.weightLogs
    val isLoading = weightHistoryViewModel.isLoading
    val isSaving = weightHistoryViewModel.isSaving
    val errorMessage = weightHistoryViewModel.errorMessage
    val successMessage = weightHistoryViewModel.successMessage
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<WeightLogEntity?>(null) }
    var deletingLog by remember { mutableStateOf<WeightLogEntity?>(null) }

    LaunchedEffect(weightHistoryViewModel) {
        weightHistoryViewModel.onUserAuthenticated()
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            showAddDialog = false
            editingLog = null
            scope.launch { snackbarHostState.showSnackbar(successMessage) }
        }
    }

    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            scope.launch { snackbarHostState.showSnackbar(errorMessage) }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Riwayat Berat Badan",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Pantau perubahan berat badanmu",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = {
                        weightHistoryViewModel.clearMessages()
                        showAddDialog = true
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Tambah catatan")
                    }
                }
            }

            item {
                WeightSummaryCard(logs = logs)
            }

            item {
                Text(
                    text = "Grafik Perkembangan",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                WeightTrendCard(logs = logs)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Riwayat Pencatatan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        weightHistoryViewModel.clearMessages()
                        showAddDialog = true
                    }) {
                        Text("+ Tambah")
                    }
                }
            }

            if (isLoading && logs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            } else if (logs.isEmpty()) {
                item { WeightEmptyState() }
            } else {
                items(logs, key = { it.id }) { log ->
                    WeightLogCard(
                        log = log,
                        onEdit = {
                            weightHistoryViewModel.clearMessages()
                            editingLog = log
                        },
                        onDelete = { deletingLog = log }
                    )
                }
            }

            if (errorMessage != null) {
                item {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        WeightLogDialog(
            title = "Tambah Catatan Berat",
            initialLog = null,
            isSaving = isSaving,
            onDismiss = { if (!isSaving) showAddDialog = false },
            onSave = { weight, notes ->
                weightHistoryViewModel.addWeightLog(weight = weight, notes = notes)
            }
        )
    }

    editingLog?.let { log ->
        WeightLogDialog(
            title = "Edit Catatan Berat",
            initialLog = log,
            isSaving = isSaving,
            onDismiss = { if (!isSaving) editingLog = null },
            onSave = { weight, notes ->
                weightHistoryViewModel.updateWeightLog(
                    id = log.id,
                    weight = weight,
                    notes = notes,
                    recordedAt = log.recordedAt
                )
            }
        )
    }

    deletingLog?.let { log ->
        AlertDialog(
            onDismissRequest = { if (!isSaving) deletingLog = null },
            title = { Text("Hapus catatan berat?") },
            text = { Text("Catatan ${log.weight} kg pada ${formatWeightDate(log.recordedAt)} akan dihapus.") },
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
                TextButton(
                    enabled = !isSaving,
                    onClick = { deletingLog = null }
                ) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun WeightSummaryCard(logs: List<WeightLogEntity>) {
    val latest = logs.maxByOrNull { it.recordedAt }
    val earliest = logs.minByOrNull { it.recordedAt }
    val difference = if (latest != null && earliest != null && latest.id != earliest.id) {
        latest.weight - earliest.weight
    } else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Berat Terakhir",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = latest?.let { "${formatWeight(it.weight)} kg" } ?: "Belum ada data",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = latest?.let { "Dicatat ${formatWeightDate(it.recordedAt)}" }
                    ?: "Tambahkan catatan pertamamu",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            if (difference != null) {
                val sign = if (difference > 0) "+" else ""
                Text(
                    text = "Perubahan sejak catatan pertama: $sign${formatWeight(difference)} kg",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun WeightTrendCard(logs: List<WeightLogEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        if (logs.size < 2) {
            Text(
                text = if (logs.isEmpty()) {
                    "Grafik akan muncul setelah kamu mencatat berat badan."
                } else {
                    "Tambahkan minimal satu catatan lagi untuk melihat grafik perkembangan."
                },
                modifier = Modifier.padding(18.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                val chronological = logs.sortedBy { it.recordedAt }
                val first = chronological.first()
                val last = chronological.last()
                Text(
                    text = "${formatWeight(first.weight)} kg  →  ${formatWeight(last.weight)} kg",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(12.dp))
                WeightLineChart(
                    logs = chronological,
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatWeightDate(first.recordedAt), style = MaterialTheme.typography.labelSmall)
                    Text(formatWeightDate(last.recordedAt), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun WeightLineChart(
    logs: List<WeightLogEntity>,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier) {
        val horizontalPadding = 12.dp.toPx()
        val verticalPadding = 12.dp.toPx()
        val chartWidth = (size.width - horizontalPadding * 2).coerceAtLeast(1f)
        val chartHeight = (size.height - verticalPadding * 2).coerceAtLeast(1f)
        val minWeight = logs.minOf { it.weight }
        val maxWeight = logs.maxOf { it.weight }
        val range = (maxWeight - minWeight).coerceAtLeast(1.0)
        val points = logs.mapIndexed { index, log ->
            val x = if (logs.size == 1) horizontalPadding + chartWidth / 2f
            else horizontalPadding + chartWidth * index / (logs.size - 1).toFloat()
            val normalized = ((log.weight - minWeight) / range).toFloat()
            val y = verticalPadding + chartHeight * (1f - normalized)
            androidx.compose.ui.geometry.Offset(x, y)
        }

        val path = Path().apply {
            points.forEachIndexed { index, point ->
                if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
            }
        }
        drawPath(path = path, color = lineColor, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()))
        points.forEach { point ->
            drawCircle(color = pointColor, radius = 5.dp.toPx(), center = point)
        }
    }
}

@Composable
private fun WeightLogCard(
    log: WeightLogEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(42.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("kg", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("${formatWeight(log.weight)} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(formatWeightDate(log.recordedAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (log.notes.isNotBlank()) {
                    Text(log.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit catatan")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus catatan", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun WeightEmptyState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("⚖️", fontSize = 34.sp)
            Text("Belum ada riwayat berat badan", fontWeight = FontWeight.Bold)
            Text(
                "Tambahkan catatan pertamamu untuk mulai melihat perkembangan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeightLogDialog(
    title: String,
    initialLog: WeightLogEntity?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Double, String) -> Unit
) {
    var weightText by remember(initialLog) { mutableStateOf(initialLog?.weight?.toString().orEmpty()) }
    var notes by remember(initialLog) { mutableStateOf(initialLog?.notes.orEmpty()) }
    var localError by remember(initialLog) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { value ->
                        weightText = value.filter { it.isDigit() || it == '.' || it == ',' }
                        localError = null
                    },
                    label = { Text("Berat badan (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan (opsional)") },
                    singleLine = true
                )
                localError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (initialLog != null) {
                    Text(
                        "Tanggal pencatatan: ${formatWeightDate(initialLog.recordedAt)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        "Tanggal pencatatan menggunakan tanggal dan waktu saat ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val weight = weightText.trim().replace(',', '.').toDoubleOrNull()
                    if (weight == null || !weight.isFinite() || weight !in 20.0..400.0) {
                        localError = "Masukkan berat badan antara 20 dan 400 kg."
                    } else {
                        localError = null
                        onSave(weight, notes)
                    }
                }
            ) {
                if (isSaving) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) { Text("Batal") }
        }
    )
}

private fun formatWeightDate(timestamp: Long): String {
    val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID"))
    return Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate().format(formatter)
}

private fun formatWeight(value: Double): String =
    String.format(Locale("id", "ID"), "%.1f", value)
