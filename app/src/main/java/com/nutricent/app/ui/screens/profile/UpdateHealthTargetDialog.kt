package com.nutricent.app.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.ui.theme.homeGreenSoft
import com.nutricent.app.ui.theme.homeTextSecondary
import com.nutricent.app.ui.theme.nutriBorderColor
import com.nutricent.app.ui.theme.nutriButtonGreen
import com.nutricent.app.ui.theme.nutriDarkGreen
import com.nutricent.app.ui.theme.nutriScreenBackground
import com.nutricent.app.util.HealthTargetCalculator
import java.text.NumberFormat
import java.util.Locale

private object HealthBounds {
    const val LOCALE_TAG = "id-ID"
    const val EMPTY_STRING = ""
    const val COMMA_CHAR = ','
    const val DOT_CHAR = '.'
    const val DOT_STRING = "."

    const val MIN_WEIGHT_KG = 20.0
    const val MAX_WEIGHT_KG = 350.0
    const val MIN_HEIGHT_CM = 80.0
    const val MAX_HEIGHT_CM = 250.0
    const val CM_PER_METER = 100.0
    const val MIN_AGE_YEARS = 10
    const val MAX_AGE_YEARS = 120
    const val MIN_BUDGET = 0L

    const val MAX_AGE_DIGITS = 3
    const val MAX_BUDGET_DIGITS = 12
    const val MAX_DECIMAL_CHARS = 6
    const val DECIMAL_FRACTION_DIGITS = 1
    const val CURRENCY_FRACTION_DIGITS = 0
    const val ZERO_DOUBLE = 0.0
    const val ZERO_LONG = 0L
    const val WHOLE_NUMBER_MODULO = 1.0
}

private object HealthCopy {
    const val SCREEN_TITLE = "Data Kesehatan & Target"
    const val ACTION_BACK = "Kembali"
    const val ACTION_SAVE = "Simpan"
    const val ACTION_SAVE_CHANGES = "Simpan Perubahan"

    const val SECTION_BODY_METRICS = "Berat & Tinggi Badan"
    const val SECTION_PERSONAL_ACTIVITY = "Informasi Personal & Aktivitas"
    const val SECTION_CALORIES_BUDGET = "Target Kalori & Keuangan"

    const val LABEL_CURRENT_WEIGHT = "Berat Saat Ini (kg)"
    const val LABEL_TARGET_WEIGHT = "Target Berat (kg)"
    const val LABEL_HEIGHT = "Tinggi Badan (cm)"
    const val LABEL_AGE = "Umur (tahun)"
    const val LABEL_SEX = "Jenis Kelamin"
    const val LABEL_ACTIVITY = "Tingkat Aktivitas Harian"
    const val LABEL_DAILY_CALORIES = "Estimasi Target Kalori Harian"
    const val LABEL_MONTHLY_BUDGET = "Budget Makan Bulanan"
    const val LABEL_BMI_PREVIEW = "Estimasi BMI Baru"

    const val UNIT_KG = "kg"
    const val UNIT_CM = "cm"
    const val UNIT_YEAR = "tahun"
    const val UNIT_KCAL = "kcal"
    const val UNIT_BMI = "kg/m²"

    const val ERR_NEGATIVE_BUDGET = "Budget bulanan tidak boleh negatif."

    fun rangeError(fieldLabel: String, minText: String, maxText: String, unit: String): String =
        "$fieldLabel harus antara $minText – $maxText $unit."

    fun examplePlaceholder(formattedSample: String): String =
        "Contoh: $formattedSample"

    fun bmiPreviewValue(formattedBmi: String): String =
        "$formattedBmi $UNIT_BMI"

    fun activeBudgetSummary(formattedCurrency: String): String =
        "Budget bulanan aktif: $formattedCurrency"
}

private enum class SexOption(
    val code: String,
    val label: String,
    private val aliases: Set<String>
) {
    FEMALE(
        code = "female",
        label = "Perempuan",
        aliases = setOf("female", "perempuan", "wanita")
    ),
    MALE(
        code = "male",
        label = "Laki-laki",
        aliases = setOf("male", "laki-laki", "pria")
    );

    fun matches(normalizedRaw: String): Boolean = normalizedRaw in aliases

    companion object {
        fun fromRaw(raw: String): SexOption {
            val normalized = raw.trim().lowercase(Locale.ROOT)
            return entries.firstOrNull { it.matches(normalized) } ?: FEMALE
        }
    }
}

private enum class ActivityOption(
    val code: String,
    val label: String,
    private val aliases: Set<String>
) {
    SEDENTARY(
        code = "sedentary",
        label = "Sangat Ringan",
        aliases = setOf("sedentary")
    ),
    LIGHT(
        code = "light",
        label = "Ringan (1–3x/mgg)",
        aliases = setOf("light")
    ),
    MODERATE(
        code = "moderate",
        label = "Sedang (3–5x/mgg)",
        aliases = setOf("moderate")
    ),
    ACTIVE(
        code = "active",
        label = "Aktif (6–7x/mgg)",
        aliases = setOf("active")
    ),
    VERY_ACTIVE(
        code = "very_active",
        label = "Sangat Aktif",
        aliases = setOf("very_active", "very active")
    );

    fun matches(normalizedRaw: String): Boolean = normalizedRaw in aliases

    companion object {
        fun fromRaw(raw: String): ActivityOption {
            val normalized = raw.trim().lowercase(Locale.ROOT)
            return entries.firstOrNull { it.matches(normalized) } ?: LIGHT
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun UpdateHealthTargetScreen(
    profile: UserEntity,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSave: (
        height: Double,
        currentWeight: Double,
        targetWeight: Double,
        age: Int,
        sex: String,
        activityLevel: String,
        monthlyBudget: Long
    ) -> Unit
) {
    val localeId = remember { Locale.forLanguageTag(HealthBounds.LOCALE_TAG) }

    var currentWeightText by remember(profile.id, profile.currentWeight) {
        mutableStateOf(formatDecimalInput(profile.currentWeight, localeId))
    }
    var targetWeightText by remember(profile.id, profile.targetWeight) {
        mutableStateOf(formatDecimalInput(profile.targetWeight, localeId))
    }
    var heightText by remember(profile.id, profile.height) {
        mutableStateOf(formatDecimalInput(profile.height, localeId))
    }
    var ageText by remember(profile.id, profile.age) {
        mutableStateOf(profile.age.toString())
    }
    var selectedSex by remember(profile.id, profile.sex) {
        mutableStateOf(SexOption.fromRaw(profile.sex))
    }
    var selectedActivity by remember(profile.id, profile.activityLevel) {
        mutableStateOf(ActivityOption.fromRaw(profile.activityLevel))
    }
    var monthlyBudgetText by remember(profile.id, profile.monthlyBudget) {
        mutableStateOf(profile.monthlyBudget.toString())
    }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.nutriButtonGreen,
        focusedLabelColor = MaterialTheme.colorScheme.nutriButtonGreen,
        cursorColor = MaterialTheme.colorScheme.nutriButtonGreen
    )

    val parsedCurrentWeight = parseLocalizedDecimal(currentWeightText) ?: HealthBounds.ZERO_DOUBLE
    val parsedHeight = parseLocalizedDecimal(heightText) ?: HealthBounds.ZERO_DOUBLE
    val previewBmi = if (parsedHeight > HealthBounds.ZERO_DOUBLE && parsedCurrentWeight > HealthBounds.ZERO_DOUBLE) {
        val meter = parsedHeight / HealthBounds.CM_PER_METER
        parsedCurrentWeight / (meter * meter)
    } else {
        HealthBounds.ZERO_DOUBLE
    }

    val parsedTargetWeight = parseLocalizedDecimal(targetWeightText)
    val parsedAge = ageText.toIntOrNull()
    val calorieEstimate = if (
        parsedCurrentWeight > 0.0 &&
        parsedTargetWeight != null && parsedTargetWeight > 0.0 &&
        parsedHeight > 0.0 &&
        parsedAge != null
    ) {
        runCatching {
            HealthTargetCalculator.calculate(
                currentWeightKg = parsedCurrentWeight,
                targetWeightKg = parsedTargetWeight,
                heightCm = parsedHeight,
                ageYears = parsedAge,
                sex = selectedSex.code,
                activityLevel = selectedActivity.code
            )
        }.getOrNull()
    } else null

    fun submitForm() {
        val cw = parseLocalizedDecimal(currentWeightText)
        val tw = parseLocalizedDecimal(targetWeightText)
        val h = parseLocalizedDecimal(heightText)
        val age = ageText.toIntOrNull()
        val budget = monthlyBudgetText.toLongOrNull()

        when {
            cw == null || cw !in HealthBounds.MIN_WEIGHT_KG..HealthBounds.MAX_WEIGHT_KG -> {
                localError = HealthCopy.rangeError(
                    fieldLabel = HealthCopy.LABEL_CURRENT_WEIGHT,
                    minText = formatDecimalInput(HealthBounds.MIN_WEIGHT_KG, localeId),
                    maxText = formatDecimalInput(HealthBounds.MAX_WEIGHT_KG, localeId),
                    unit = HealthCopy.UNIT_KG
                )
            }
            tw == null || tw !in HealthBounds.MIN_WEIGHT_KG..HealthBounds.MAX_WEIGHT_KG -> {
                localError = HealthCopy.rangeError(
                    fieldLabel = HealthCopy.LABEL_TARGET_WEIGHT,
                    minText = formatDecimalInput(HealthBounds.MIN_WEIGHT_KG, localeId),
                    maxText = formatDecimalInput(HealthBounds.MAX_WEIGHT_KG, localeId),
                    unit = HealthCopy.UNIT_KG
                )
            }
            h == null || h !in HealthBounds.MIN_HEIGHT_CM..HealthBounds.MAX_HEIGHT_CM -> {
                localError = HealthCopy.rangeError(
                    fieldLabel = HealthCopy.LABEL_HEIGHT,
                    minText = formatDecimalInput(HealthBounds.MIN_HEIGHT_CM, localeId),
                    maxText = formatDecimalInput(HealthBounds.MAX_HEIGHT_CM, localeId),
                    unit = HealthCopy.UNIT_CM
                )
            }
            age == null || age !in HealthBounds.MIN_AGE_YEARS..HealthBounds.MAX_AGE_YEARS -> {
                localError = HealthCopy.rangeError(
                    fieldLabel = HealthCopy.LABEL_AGE,
                    minText = formatInteger(HealthBounds.MIN_AGE_YEARS, localeId),
                    maxText = formatInteger(HealthBounds.MAX_AGE_YEARS, localeId),
                    unit = HealthCopy.UNIT_YEAR
                )
            }
            budget == null || budget < HealthBounds.MIN_BUDGET -> {
                localError = HealthCopy.ERR_NEGATIVE_BUDGET
            }
            else -> {
                localError = null
                onSave(h, cw, tw, age, selectedSex.code, selectedActivity.code, budget)
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.nutriScreenBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.nutriScreenBackground
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isSaving) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = HealthCopy.ACTION_BACK,
                            tint = MaterialTheme.colorScheme.nutriDarkGreen
                        )
                    }
                },
                title = {
                    Text(
                        text = HealthCopy.SCREEN_TITLE,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                },
                actions = {
                    TextButton(
                        enabled = !isSaving,
                        onClick = { submitForm() }
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.nutriButtonGreen
                            )
                        } else {
                            Text(
                                text = HealthCopy.ACTION_SAVE,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.nutriButtonGreen
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HealthFormCard(title = HealthCopy.SECTION_BODY_METRICS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = currentWeightText,
                        onValueChange = {
                            currentWeightText = filterDecimal(it)
                            localError = null
                        },
                        label = { Text(HealthCopy.LABEL_CURRENT_WEIGHT, style = MaterialTheme.typography.labelSmall) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetWeightText,
                        onValueChange = {
                            targetWeightText = filterDecimal(it)
                            localError = null
                        },
                        label = { Text(HealthCopy.LABEL_TARGET_WEIGHT, style = MaterialTheme.typography.labelSmall) },
                        textStyle = MaterialTheme.typography.bodyLarge,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = heightText,
                    onValueChange = {
                        heightText = filterDecimal(it)
                        localError = null
                    },
                    label = { Text(HealthCopy.LABEL_HEIGHT, style = MaterialTheme.typography.labelMedium) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (previewBmi > HealthBounds.ZERO_DOUBLE) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.homeGreenSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = HealthCopy.LABEL_BMI_PREVIEW,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.homeTextSecondary
                                )
                                Text(
                                    text = HealthCopy.bmiPreviewValue(formatDecimalInput(previewBmi, localeId)),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.nutriDarkGreen
                                )
                            }
                            calorieEstimate?.let {
                                Text(
                                    text = if (parsedAge != null && parsedAge < 18) {
                                        "Kategori BMI dewasa tidak digunakan untuk usia di bawah 18 tahun."
                                    } else {
                                        "Kategori: ${it.bmiCategory}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.homeTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            HealthFormCard(title = HealthCopy.SECTION_PERSONAL_ACTIVITY) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = {
                        ageText = it.filter(Char::isDigit).take(HealthBounds.MAX_AGE_DIGITS)
                        localError = null
                    },
                    label = { Text(HealthCopy.LABEL_AGE, style = MaterialTheme.typography.labelMedium) },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = HealthCopy.LABEL_SEX,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SexOption.entries.forEach { option ->
                        val selected = selectedSex == option
                        FilterChip(
                            selected = selected,
                            onClick = { selectedSex = option },
                            label = {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = MaterialTheme.shapes.small,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.nutriButtonGreen,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.homeGreenSoft,
                                labelColor = MaterialTheme.colorScheme.nutriDarkGreen
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.nutriBorderColor,
                                selectedBorderColor = MaterialTheme.colorScheme.nutriButtonGreen
                            )
                        )
                    }
                }

                Text(
                    text = HealthCopy.LABEL_ACTIVITY,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ActivityOption.entries.forEach { option ->
                        val selected = selectedActivity == option
                        FilterChip(
                            selected = selected,
                            onClick = { selectedActivity = option },
                            label = {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = MaterialTheme.shapes.small,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.nutriButtonGreen,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.homeGreenSoft,
                                labelColor = MaterialTheme.colorScheme.nutriDarkGreen
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.nutriBorderColor,
                                selectedBorderColor = MaterialTheme.colorScheme.nutriButtonGreen
                            )
                        )
                    }
                }
            }

            HealthFormCard(title = HealthCopy.SECTION_CALORIES_BUDGET) {
                val sampleBudget = formatInteger(
                    profile.monthlyBudget.coerceAtLeast(HealthBounds.MIN_BUDGET)
                        .coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
                    localeId
                )

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.homeGreenSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = HealthCopy.LABEL_DAILY_CALORIES,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.nutriDarkGreen
                        )
                        Text(
                            text = calorieEstimate?.let {
                                "${formatInteger(it.targetCalories, localeId)} ${HealthCopy.UNIT_KCAL}/hari"
                            } ?: "Lengkapi data kesehatan untuk menghitung target kalori otomatis.",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.nutriDarkGreen
                        )
                        Text(
                            text = calorieEstimate?.goalDescription
                                ?: "Perhitungan menggunakan berat, tinggi, umur, jenis kelamin, aktivitas, dan target berat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.homeTextSecondary
                        )
                        calorieEstimate?.let {
                            Text(
                                text = "Estimasi kebutuhan pemeliharaan: ${formatInteger(it.maintenanceCalories, localeId)} kcal/hari",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.homeTextSecondary
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = monthlyBudgetText,
                    onValueChange = {
                        monthlyBudgetText = it.filter(Char::isDigit).take(HealthBounds.MAX_BUDGET_DIGITS)
                        localError = null
                    },
                    label = { Text(HealthCopy.LABEL_MONTHLY_BUDGET, style = MaterialTheme.typography.labelMedium) },
                    placeholder = {
                        Text(
                            text = HealthCopy.examplePlaceholder(sampleBudget),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                val previewBudget = monthlyBudgetText.toLongOrNull() ?: HealthBounds.MIN_BUDGET
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.homeGreenSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = HealthCopy.activeBudgetSummary(formatBudgetRupiah(previewBudget, localeId)),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.nutriDarkGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            (localError ?: errorMessage)?.let { msg ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Button(
                onClick = { submitForm() },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.nutriButtonGreen
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = HealthCopy.ACTION_SAVE_CHANGES,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HealthFormCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )
                content()
            }
        )
    }
}

private fun parseLocalizedDecimal(raw: String): Double? {
    val cleaned = raw.trim().replace(HealthBounds.COMMA_CHAR, HealthBounds.DOT_CHAR)
    if (cleaned.isEmpty() || cleaned == HealthBounds.DOT_STRING) return null
    return cleaned.toDoubleOrNull()
}

private fun filterDecimal(raw: String): String {
    val normalized = raw.replace(HealthBounds.COMMA_CHAR, HealthBounds.DOT_CHAR)
    val sb = StringBuilder()
    var hasDot = false
    for (ch in normalized) {
        if (ch.isDigit()) {
            sb.append(ch)
        } else if (ch == HealthBounds.DOT_CHAR && !hasDot && sb.isNotEmpty()) {
            hasDot = true
            sb.append(ch)
        }
    }
    return sb.toString().take(HealthBounds.MAX_DECIMAL_CHARS)
}

private fun formatDecimalInput(value: Double, locale: Locale): String {
    return if (value % HealthBounds.WHOLE_NUMBER_MODULO == HealthBounds.ZERO_DOUBLE) {
        NumberFormat.getIntegerInstance(locale).format(value.toLong())
    } else {
        NumberFormat.getNumberInstance(locale).apply {
            minimumFractionDigits = HealthBounds.DECIMAL_FRACTION_DIGITS
            maximumFractionDigits = HealthBounds.DECIMAL_FRACTION_DIGITS
        }.format(value)
    }
}

private fun formatInteger(value: Int, locale: Locale): String {
    return NumberFormat.getIntegerInstance(locale).format(value)
}

private fun formatBudgetRupiah(amount: Long, locale: Locale): String {
    return NumberFormat.getCurrencyInstance(locale).apply {
        maximumFractionDigits = HealthBounds.CURRENCY_FRACTION_DIGITS
    }.format(amount)
}