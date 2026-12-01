package com.nutricent.app.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nutricent.app.R
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.ui.components.AppBottomBar
import com.nutricent.app.ui.components.BottomTab
import com.nutricent.app.ui.components.ThemeSettingsMenu
import com.nutricent.app.ui.theme.FontScaleMode
import com.nutricent.app.ui.theme.FontScalePreferences
import com.nutricent.app.ui.theme.homeGreenSoft
import com.nutricent.app.ui.theme.homeGreenTrack
import com.nutricent.app.ui.theme.homeNotificationRed
import com.nutricent.app.ui.theme.homeTextSecondary
import com.nutricent.app.ui.theme.nutriBorderColor
import com.nutricent.app.ui.theme.nutriButtonGreen
import com.nutricent.app.ui.theme.nutriDarkGreen
import com.nutricent.app.ui.theme.nutriScreenBackground
import com.nutricent.app.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

private object ProfileDisplayConfig {
    const val LOCALE_TAG = "id-ID"
    const val AVATAR_DIR_NAME = "profile_avatars"
    const val AVATAR_FILE_PREFIX = "avatar_"
    const val AVATAR_CACHE_PREFIX = "profile_avatar_"
    const val AVATAR_FILE_EXTENSION = ".jpg"
    const val ID_SANITIZE_PATTERN = "[^a-zA-Z0-9_-]"
    const val ID_SANITIZE_REPLACEMENT = "_"
    const val WHITESPACE_SPLIT_PATTERN = "\\s+"
    const val EMPTY_STRING = ""
    const val FALLBACK_INITIAL = "?"
    const val MAX_INITIALS = 2

    const val CM_PER_METER = 100.0
    const val ZERO_DOUBLE = 0.0
    const val TARGET_REACHED_EPSILON = 0.05
    const val DECIMAL_DIGITS = 1
    const val CURRENCY_FRACTION_DIGITS = 0

    const val BMI_UNDERWEIGHT_MAX = 18.5
    const val BMI_IDEAL_MAX = 23.0
    const val BMI_OVERWEIGHT_MAX = 25.0
    const val BMI_SCALE_MIN = 15.0
    const val BMI_SCALE_RANGE = 20.0
    const val PROGRESS_MIN = 0f
    const val PROGRESS_MAX = 1f
    const val DIVIDER_ALPHA = 0.5f
    const val BUTTON_BORDER_ALPHA = 0.4f
    const val HISTORY_BORDER_ALPHA = 0.35f
    const val ERROR_BORDER_ALPHA = 0.2f
}

private object ProfileCopy {
    const val SCREEN_TITLE = "Profil Saya"
    const val SCREEN_SUBTITLE = "Kelola akun, informasi diri, dan target kesehatanmu"
    const val MISSING_PROFILE_MESSAGE = "Data profil belum tersedia untuk akun ini."
    const val ACCOUNT_UPDATE_PROCESSING = "Permintaan pembaruan akun diproses"
    const val COMING_SOON_MESSAGE = "Segera Hadir"
    const val NO_NOTIFICATIONS_MESSAGE = "Belum ada notifikasi baru"

    const val SECTION_PERSONAL_INFO = "Informasi Personal"
    const val SECTION_TARGET_BUDGET = "Target Kesehatan & Budget"
    const val FONT_SIZE_CARD_TITLE = "Ukuran Teks Aplikasi"

    const val LABEL_EMAIL = "Email"
    const val LABEL_AGE = "Umur"
    const val LABEL_SEX = "Jenis kelamin"
    const val LABEL_HEIGHT = "Tinggi badan"
    const val LABEL_ACTIVITY = "Tingkat aktivitas"
    const val LABEL_DAILY_CALORIES = "Target kalori harian"
    const val LABEL_MONTHLY_BUDGET = "Budget bulanan"

    const val UNIT_YEAR = "tahun"
    const val UNIT_CM = "cm"
    const val UNIT_KG = "kg"
    const val UNIT_KCAL = "kcal"
    const val UNIT_BMI = "kg/m²"
    const val BMI_MISSING_VALUE = "--"

    const val MEMBER_BADGE = "NutriCent Member"
    const val EDIT_ACCOUNT_ACTION = "Akun"
    const val METRIC_CURRENT = "Sekarang"
    const val METRIC_TARGET = "Target"
    const val METRIC_HEIGHT = "Tinggi"

    const val BMI_CARD_TITLE = "Status BMI & Berat Badan"
    const val BMI_IDEAL_RANGE_TEXT = "Rentang ideal BMI dewasa: 18.5 – 22.9"
    const val BMI_CAT_UNAVAILABLE = "Belum tersedia"
    const val BMI_CAT_UNDERWEIGHT = "Kurang"
    const val BMI_CAT_IDEAL = "Ideal / Normal"
    const val BMI_CAT_OVERWEIGHT = "Berlebih"
    const val BMI_CAT_OBESE = "Obesitas"
    const val BMI_SCALE_UNDERWEIGHT = "Kurang"
    const val BMI_SCALE_IDEAL = "Ideal"
    const val BMI_SCALE_OVERWEIGHT = "Berlebih"
    const val BMI_SCALE_OBESE = "Obesitas"

    const val PROGRESS_CARD_TITLE = "Perjalanan Menuju Target"
    const val HISTORY_BUTTON = "Riwayat Berat"
    const val TARGET_REACHED_TITLE = "Target berat badan tercapai!"
    const val UPDATE_HEALTH_BUTTON = "Update Data Kesehatan & Target"

    const val CENTY_HEADER = "Centy says:"
    const val CENTY_GOAL_REACHED = "Hebat! Target berat badanmu sudah tercapai. Tetap jaga pola hidup sehat, ya!"
    const val CENTY_LOSING_WEIGHT = "Jangan terburu-buru! Perubahan kecil dan konsisten akan membantumu mencapai target."
    const val CENTY_GAINING_WEIGHT = "Tetap semangat! Pertahankan pola makan bergizi dan aktivitas sehatmu."

    const val LOGOUT_BUTTON = "Keluar dari Akun"
    const val LOGOUT_DIALOG_TITLE = "Konfirmasi Keluar"
    const val LOGOUT_DIALOG_MESSAGE = "Yakin ingin keluar dari akun NutriCent?"
    const val LOGOUT_CONFIRM = "Ya, Keluar"
    const val LOGOUT_CANCEL = "Batal"

    const val CD_LOGO = "Logo NutriCent"
    const val CD_NOTIFICATION = "Notifikasi"
    const val CD_AVATAR = "Foto Profil"
    const val CD_MASCOT = "Maskot Centy"

    fun remainingToTarget(formattedDiff: String): String =
        "$formattedDiff ${UNIT_KG} lagi menuju target"

    fun currentWeightSummary(formattedWeight: String): String =
        "${METRIC_CURRENT}: $formattedWeight ${UNIT_KG}"

    fun targetWeightSummary(formattedWeight: String): String =
        "${METRIC_TARGET}: $formattedWeight ${UNIT_KG}"
}

private object ProfileDomainLabels {
    const val SEX_FEMALE_EN = "female"
    const val SEX_FEMALE_ID = "perempuan"
    const val SEX_FEMALE_ALT = "wanita"
    const val SEX_FEMALE_DISPLAY = "Perempuan"

    const val SEX_MALE_EN = "male"
    const val SEX_MALE_ID = "laki-laki"
    const val SEX_MALE_ALT = "pria"
    const val SEX_MALE_DISPLAY = "Laki-laki"

    const val ACTIVITY_SEDENTARY = "sedentary"
    const val ACTIVITY_SEDENTARY_DISPLAY = "Sangat Ringan (Jarang Olahraga)"

    const val ACTIVITY_LIGHT = "light"
    const val ACTIVITY_LIGHT_DISPLAY = "Ringan (1–3x seminggu)"

    const val ACTIVITY_MODERATE = "moderate"
    const val ACTIVITY_MODERATE_DISPLAY = "Sedang (3–5x seminggu)"

    const val ACTIVITY_ACTIVE = "active"
    const val ACTIVITY_ACTIVE_DISPLAY = "Aktif (6–7x seminggu)"

    const val ACTIVITY_VERY_ACTIVE_SPACE = "very active"
    const val ACTIVITY_VERY_ACTIVE_UNDERSCORE = "very_active"
    const val ACTIVITY_VERY_ACTIVE_DISPLAY = "Sangat Aktif"
}

@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onNavigateToHome: () -> Unit = {},
    onNavigateToJournal: () -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
    onNavigateToWeightHistory: () -> Unit = {},
    onNavigateToAnalytics: () -> Unit = {},
    onComingSoon: () -> Unit = {},
    onLogoutSuccess: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = profileViewModel.profile
    val isLoading = profileViewModel.isLoading
    val isSaving = profileViewModel.isSaving
    val errorMessage = profileViewModel.errorMessage
    val successMessage = profileViewModel.successMessage

    var showEditAccountScreen by remember { mutableStateOf(false) }
    var showUpdateHealthDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(profileViewModel) {
        profileViewModel.onUserAuthenticated()
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            showEditAccountScreen = false
            showUpdateHealthDialog = false
        }
    }

    if (showEditAccountScreen && profile != null) {
        EditAccountScreen(
            profile = profile,
            isSaving = isSaving,
            errorMessage = errorMessage,
            onBack = {
                if (!isSaving) {
                    showEditAccountScreen = false
                    profileViewModel.clearMessages()
                }
            },
            onSaveAccount = { updatedName, updatedEmail, newPassword ->
                profileViewModel.updateProfile(
                    fullName = updatedName,
                    height = profile.height,
                    currentWeight = profile.currentWeight,
                    targetWeight = profile.targetWeight,
                    age = profile.age,
                    sex = profile.sex,
                    activityLevel = profile.activityLevel,
                    dailyCalorieTarget = profile.dailyCalorieTarget,
                    monthlyBudget = profile.monthlyBudget
                )
                if (updatedEmail != profile.email || newPassword.isNotBlank()) {
                    scope.launch {
                        snackbarHostState.showSnackbar(ProfileCopy.ACCOUNT_UPDATE_PROCESSING)
                    }
                }
            }
        )
        return
    }

    if (showUpdateHealthDialog && profile != null) {
        UpdateHealthTargetScreen(
            profile = profile,
            isSaving = isSaving,
            errorMessage = errorMessage,
            onBack = {
                if (!isSaving) {
                    showUpdateHealthDialog = false
                    profileViewModel.clearMessages()
                }
            },
            onSave = { height, currentWeight, targetWeight, age, sex, activityLevel, dailyCalorieTarget, monthlyBudget ->
                profileViewModel.updateProfile(
                    fullName = profile.fullName,
                    height = height,
                    currentWeight = currentWeight,
                    targetWeight = targetWeight,
                    age = age,
                    sex = sex,
                    activityLevel = activityLevel,
                    dailyCalorieTarget = dailyCalorieTarget,
                    monthlyBudget = monthlyBudget
                )
            }
        )
        return
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.nutriScreenBackground,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            AppBottomBar(
                selected = BottomTab.PROFILE,
                onHomeClick = onNavigateToHome,
                onJournalClick = onNavigateToJournal,
                onScanClick = onNavigateToScanner,
                onAnalyticsClick = onNavigateToAnalytics,
                onComingSoon = {
                    onComingSoon()
                    scope.launch { snackbarHostState.showSnackbar(ProfileCopy.COMING_SOON_MESSAGE) }
                },
                onProfileClick = {}
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileTopBar(
                onNotificationClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar(ProfileCopy.NO_NOTIFICATIONS_MESSAGE)
                    }
                }
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = ProfileCopy.SCREEN_TITLE,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )
                Text(
                    text = ProfileCopy.SCREEN_SUBTITLE,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
            }

            when {
                isLoading && profile == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.nutriButtonGreen
                        )
                    }
                }

                profile == null -> {
                    ProfileMessageCard(
                        message = errorMessage ?: ProfileCopy.MISSING_PROFILE_MESSAGE,
                        isError = errorMessage != null
                    )
                }

                else -> {
                    ProfileOverviewCard(
                        profile = profile,
                        onEditAccount = {
                            profileViewModel.clearMessages()
                            showEditAccountScreen = true
                        }
                    )

                    ProfileBmiCard(
                        weight = profile.currentWeight,
                        height = profile.height
                    )

                    ProfileWeightProgressCard(
                        currentWeight = profile.currentWeight,
                        targetWeight = profile.targetWeight,
                        onUpdateHealthData = {
                            profileViewModel.clearMessages()
                            showUpdateHealthDialog = true
                        },
                        onHistory = onNavigateToWeightHistory
                    )

                    ProfileFontSizeCard()

                    ProfileSectionCard(title = ProfileCopy.SECTION_PERSONAL_INFO) {
                        ProfileInfoRow(ProfileCopy.LABEL_EMAIL, profile.email)
                        ProfileInfoRow(ProfileCopy.LABEL_AGE, "${profile.age} ${ProfileCopy.UNIT_YEAR}")
                        ProfileInfoRow(ProfileCopy.LABEL_SEX, formatSexLabel(profile.sex))
                        ProfileInfoRow(ProfileCopy.LABEL_HEIGHT, "${profile.height} ${ProfileCopy.UNIT_CM}")
                        ProfileInfoRow(ProfileCopy.LABEL_ACTIVITY, formatActivityLabel(profile.activityLevel))
                    }

                    ProfileSectionCard(title = ProfileCopy.SECTION_TARGET_BUDGET) {
                        ProfileInfoRow(
                            ProfileCopy.LABEL_DAILY_CALORIES,
                            "${formatProfileNumber(profile.dailyCalorieTarget)} ${ProfileCopy.UNIT_KCAL}"
                        )
                        ProfileInfoRow(
                            ProfileCopy.LABEL_MONTHLY_BUDGET,
                            formatRupiah(profile.monthlyBudget)
                        )
                    }

                    ProfileCentyCard(
                        currentWeight = profile.currentWeight,
                        targetWeight = profile.targetWeight
                    )

                    errorMessage?.let {
                        ProfileMessageCard(message = it, isError = true)
                    }
                    successMessage?.let {
                        ProfileMessageCard(message = it)
                    }

                    Button(
                        onClick = { showLogoutDialog = true },
                        enabled = !profileViewModel.isLoggingOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        if (profileViewModel.isLoggingOut) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            text = ProfileCopy.LOGOUT_BUTTON,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!profileViewModel.isLoggingOut) showLogoutDialog = false
            },
            shape = MaterialTheme.shapes.large,
            title = {
                Text(
                    text = ProfileCopy.LOGOUT_DIALOG_TITLE,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = ProfileCopy.LOGOUT_DIALOG_MESSAGE,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    enabled = !profileViewModel.isLoggingOut,
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    onClick = {
                        profileViewModel.logout {
                            showLogoutDialog = false
                            onLogoutSuccess()
                        }
                    }
                ) {
                    Text(ProfileCopy.LOGOUT_CONFIRM, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !profileViewModel.isLoggingOut,
                    onClick = { showLogoutDialog = false }
                ) {
                    Text(ProfileCopy.LOGOUT_CANCEL, style = MaterialTheme.typography.labelLarge)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun ProfileFontSizeCard() {
    val context = LocalContext.current
    val currentMode = FontScalePreferences.mode

    ProfileWhiteCard {
        Text(
            text = ProfileCopy.FONT_SIZE_CARD_TITLE,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )
        Text(
            text = currentMode.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )

        Spacer(Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FontScaleMode.entries.forEach { option ->
                val isSelected = currentMode == option
                OutlinedButton(
                    onClick = { FontScalePreferences.setMode(context, option) },
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.nutriButtonGreen
                        } else {
                            MaterialTheme.colorScheme.nutriBorderColor
                        }
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.nutriButtonGreen
                        } else {
                            MaterialTheme.colorScheme.homeGreenSoft
                        },
                        contentColor = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.nutriDarkGreen
                        }
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileTopBar(onNotificationClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Image(
            painter = painterResource(R.drawable.logo_nutricent),
            contentDescription = ProfileCopy.CD_LOGO,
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
                        contentDescription = ProfileCopy.CD_NOTIFICATION,
                        tint = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.homeNotificationRed)
                            .align(Alignment.TopEnd)
                    )
                }
            }
            ThemeSettingsMenu()
        }
    }
}

@Composable
private fun ProfileOverviewCard(
    profile: UserEntity,
    onEditAccount: () -> Unit
) {
    val context = LocalContext.current
    val localeId = remember { Locale.forLanguageTag(ProfileDisplayConfig.LOCALE_TAG) }
    val sanitizedId = profile.id.toString().replace(
        Regex(ProfileDisplayConfig.ID_SANITIZE_PATTERN),
        ProfileDisplayConfig.ID_SANITIZE_REPLACEMENT
    )
    val avatarFile = remember(profile.id) {
        File(
            File(context.filesDir, ProfileDisplayConfig.AVATAR_DIR_NAME),
            "${ProfileDisplayConfig.AVATAR_FILE_PREFIX}${sanitizedId}${ProfileDisplayConfig.AVATAR_FILE_EXTENSION}"
        )
    }
    val avatarVersion = if (avatarFile.exists()) avatarFile.lastModified() else 0L

    val initials = remember(profile.fullName) {
        val parts = profile.fullName.trim().split(Regex(ProfileDisplayConfig.WHITESPACE_SPLIT_PATTERN))
            .filter { it.isNotBlank() }
        if (parts.isEmpty()) ProfileDisplayConfig.FALLBACK_INITIAL
        else parts.take(ProfileDisplayConfig.MAX_INITIALS)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString(ProfileDisplayConfig.EMPTY_STRING)
            .ifBlank { ProfileDisplayConfig.FALLBACK_INITIAL }
    }

    ProfileWhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.homeGreenTrack),
                contentAlignment = Alignment.Center
            ) {
                if (avatarFile.exists()) {
                    val cacheKey = "${ProfileDisplayConfig.AVATAR_CACHE_PREFIX}${sanitizedId}_$avatarVersion"
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(avatarFile)
                            .memoryCacheKey(cacheKey)
                            .diskCacheKey(cacheKey)
                            .crossfade(true)
                            .build(),
                        contentDescription = ProfileCopy.CD_AVATAR,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
                Text(
                    text = ProfileCopy.MEMBER_BADGE,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.nutriButtonGreen
                )
            }

            OutlinedButton(
                onClick = onEditAccount,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.nutriButtonGreen.copy(alpha = ProfileDisplayConfig.BUTTON_BORDER_ALPHA)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.homeGreenSoft,
                    contentColor = MaterialTheme.colorScheme.nutriDarkGreen
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.nutriButtonGreen
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = ProfileCopy.EDIT_ACCOUNT_ACTION,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileOverviewMetric(
                label = ProfileCopy.METRIC_CURRENT,
                value = "${profile.currentWeight.formatWeight(localeId)} ${ProfileCopy.UNIT_KG}",
                modifier = Modifier.weight(1f)
            )
            ProfileOverviewMetric(
                label = ProfileCopy.METRIC_TARGET,
                value = "${profile.targetWeight.formatWeight(localeId)} ${ProfileCopy.UNIT_KG}",
                modifier = Modifier.weight(1f)
            )
            ProfileOverviewMetric(
                label = ProfileCopy.METRIC_HEIGHT,
                value = "${NumberFormat.getIntegerInstance(localeId).format(profile.height.toLong())} ${ProfileCopy.UNIT_CM}",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ProfileOverviewMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.homeGreenSoft)
            .padding(horizontal = 6.dp, vertical = 11.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )
    }
}

@Composable
private fun ProfileBmiCard(
    weight: Double,
    height: Double
) {
    val localeId = remember { Locale.forLanguageTag(ProfileDisplayConfig.LOCALE_TAG) }
    val heightMeter = height / ProfileDisplayConfig.CM_PER_METER
    val bmi = if (heightMeter > ProfileDisplayConfig.ZERO_DOUBLE) {
        weight / (heightMeter * heightMeter)
    } else {
        ProfileDisplayConfig.ZERO_DOUBLE
    }

    val category = when {
        bmi <= ProfileDisplayConfig.ZERO_DOUBLE -> ProfileCopy.BMI_CAT_UNAVAILABLE
        bmi < ProfileDisplayConfig.BMI_UNDERWEIGHT_MAX -> ProfileCopy.BMI_CAT_UNDERWEIGHT
        bmi < ProfileDisplayConfig.BMI_IDEAL_MAX -> ProfileCopy.BMI_CAT_IDEAL
        bmi < ProfileDisplayConfig.BMI_OVERWEIGHT_MAX -> ProfileCopy.BMI_CAT_OVERWEIGHT
        else -> ProfileCopy.BMI_CAT_OBESE
    }

    val progress = ((bmi - ProfileDisplayConfig.BMI_SCALE_MIN) / ProfileDisplayConfig.BMI_SCALE_RANGE)
        .toFloat()
        .coerceIn(ProfileDisplayConfig.PROGRESS_MIN, ProfileDisplayConfig.PROGRESS_MAX)

    ProfileWhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = ProfileCopy.BMI_CARD_TITLE,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Text(
                text = category,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.nutriButtonGreen,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.homeGreenSoft)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = if (bmi > ProfileDisplayConfig.ZERO_DOUBLE) bmi.formatWeight(localeId) else ProfileCopy.BMI_MISSING_VALUE,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = ProfileCopy.UNIT_BMI,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.homeTextSecondary,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }

        Text(
            text = ProfileCopy.BMI_IDEAL_RANGE_TEXT,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )

        Spacer(Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = MaterialTheme.colorScheme.nutriButtonGreen,
            trackColor = MaterialTheme.colorScheme.homeGreenTrack,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(ProfileCopy.BMI_SCALE_UNDERWEIGHT, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.homeTextSecondary)
            Text(ProfileCopy.BMI_SCALE_IDEAL, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.nutriButtonGreen)
            Text(ProfileCopy.BMI_SCALE_OVERWEIGHT, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.homeTextSecondary)
            Text(ProfileCopy.BMI_SCALE_OBESE, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.homeTextSecondary)
        }
    }
}

@Composable
private fun ProfileWeightProgressCard(
    currentWeight: Double,
    targetWeight: Double,
    onUpdateHealthData: () -> Unit,
    onHistory: () -> Unit
) {
    val localeId = remember { Locale.forLanguageTag(ProfileDisplayConfig.LOCALE_TAG) }
    val difference = abs(currentWeight - targetWeight)
    val reached = difference < ProfileDisplayConfig.TARGET_REACHED_EPSILON

    ProfileWhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = ProfileCopy.PROGRESS_CARD_TITLE,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            OutlinedButton(
                onClick = onHistory,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.nutriButtonGreen.copy(alpha = ProfileDisplayConfig.HISTORY_BORDER_ALPHA)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.homeGreenSoft,
                    contentColor = MaterialTheme.colorScheme.nutriDarkGreen
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.nutriButtonGreen
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = ProfileCopy.HISTORY_BUTTON,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Text(
            text = if (reached) ProfileCopy.TARGET_REACHED_TITLE
            else ProfileCopy.remainingToTarget(difference.formatWeight(localeId)),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )

        Spacer(Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = ProfileCopy.currentWeightSummary(currentWeight.formatWeight(localeId)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.homeTextSecondary
            )
            Text(
                text = ProfileCopy.targetWeightSummary(targetWeight.formatWeight(localeId)),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.homeTextSecondary
            )
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = onUpdateHealthData,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.nutriButtonGreen
            ),
            contentPadding = PaddingValues(vertical = 10.dp)
        ) {
            Text(
                text = ProfileCopy.UPDATE_HEALTH_BUTTON,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

private fun Double.formatWeight(locale: Locale): String =
    NumberFormat.getNumberInstance(locale).apply {
        minimumFractionDigits = ProfileDisplayConfig.DECIMAL_DIGITS
        maximumFractionDigits = ProfileDisplayConfig.DECIMAL_DIGITS
    }.format(this)

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    ProfileWhiteCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.homeTextSecondary
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.nutriBorderColor.copy(alpha = ProfileDisplayConfig.DIVIDER_ALPHA))
    }
}

@Composable
private fun ProfileCentyCard(
    currentWeight: Double,
    targetWeight: Double
) {
    val message = when {
        abs(currentWeight - targetWeight) < ProfileDisplayConfig.TARGET_REACHED_EPSILON ->
            ProfileCopy.CENTY_GOAL_REACHED
        currentWeight > targetWeight ->
            ProfileCopy.CENTY_LOSING_WEIGHT
        else ->
            ProfileCopy.CENTY_GAINING_WEIGHT
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.homeGreenSoft)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.nutriBorderColor,
                shape = MaterialTheme.shapes.large
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ProfileCopy.CENTY_HEADER,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.nutriDarkGreen,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.nutriBorderColor,
                        shape = MaterialTheme.shapes.medium
                    )
                    .padding(12.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        Image(
            painter = painterResource(R.drawable.maskot_nutricent),
            contentDescription = ProfileCopy.CD_MASCOT,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(80.dp)
        )
    }
}

@Composable
private fun ProfileWhiteCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.nutriBorderColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
}

@Composable
private fun ProfileMessageCard(
    message: String,
    isError: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = if (isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.homeGreenSoft
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isError) MaterialTheme.colorScheme.error.copy(alpha = ProfileDisplayConfig.ERROR_BORDER_ALPHA)
            else MaterialTheme.colorScheme.nutriBorderColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.nutriDarkGreen
        )
    }
}

private fun formatSexLabel(raw: String): String {
    return when (raw.trim().lowercase(Locale.ROOT)) {
        ProfileDomainLabels.SEX_FEMALE_EN,
        ProfileDomainLabels.SEX_FEMALE_ID,
        ProfileDomainLabels.SEX_FEMALE_ALT -> ProfileDomainLabels.SEX_FEMALE_DISPLAY

        ProfileDomainLabels.SEX_MALE_EN,
        ProfileDomainLabels.SEX_MALE_ID,
        ProfileDomainLabels.SEX_MALE_ALT -> ProfileDomainLabels.SEX_MALE_DISPLAY

        else -> raw
    }
}

private fun formatActivityLabel(raw: String): String {
    return when (raw.trim().lowercase(Locale.ROOT)) {
        ProfileDomainLabels.ACTIVITY_SEDENTARY -> ProfileDomainLabels.ACTIVITY_SEDENTARY_DISPLAY
        ProfileDomainLabels.ACTIVITY_LIGHT -> ProfileDomainLabels.ACTIVITY_LIGHT_DISPLAY
        ProfileDomainLabels.ACTIVITY_MODERATE -> ProfileDomainLabels.ACTIVITY_MODERATE_DISPLAY
        ProfileDomainLabels.ACTIVITY_ACTIVE -> ProfileDomainLabels.ACTIVITY_ACTIVE_DISPLAY
        ProfileDomainLabels.ACTIVITY_VERY_ACTIVE_SPACE,
        ProfileDomainLabels.ACTIVITY_VERY_ACTIVE_UNDERSCORE -> ProfileDomainLabels.ACTIVITY_VERY_ACTIVE_DISPLAY
        else -> raw
    }
}

private fun formatProfileNumber(value: Int): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag(ProfileDisplayConfig.LOCALE_TAG)).format(value)

private fun formatRupiah(amount: Long): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag(ProfileDisplayConfig.LOCALE_TAG)).apply {
        maximumFractionDigits = ProfileDisplayConfig.CURRENCY_FRACTION_DIGITS
    }.format(amount)