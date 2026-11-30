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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutricent.app.R
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.ui.components.AppBottomBar
import com.nutricent.app.ui.components.BottomTab
import com.nutricent.app.ui.components.ThemeSettingsMenu
import com.nutricent.app.ui.theme.homeGreenSoft
import com.nutricent.app.ui.theme.homeGreenTrack
import com.nutricent.app.ui.theme.homeTextSecondary
import com.nutricent.app.ui.theme.nutriBorderColor
import com.nutricent.app.ui.theme.nutriButtonGreen
import com.nutricent.app.ui.theme.nutriDarkGreen
import com.nutricent.app.ui.theme.nutriScreenBackground
import com.nutricent.app.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

/**
 * Profile screen NutriCent.
 * UI menggunakan ProfileViewModel sebagai sumber data; tidak mengakses Room/Supabase langsung.
 */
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

    var showEditDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(profileViewModel) {
        profileViewModel.onUserAuthenticated()
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) showEditDialog = false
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
                    scope.launch { snackbarHostState.showSnackbar("Segera Hadir") }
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
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            ProfileTopBar(
                onNotificationClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Belum ada notifikasi baru")
                    }
                }
            )

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Profil Saya",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )
                Text(
                    text = "Kelola informasi diri dan target kesehatanmu",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
            }

            when {
                isLoading && profile == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 55.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.nutriButtonGreen
                        )
                    }
                }

                profile == null -> {
                    ProfileMessageCard(
                        message = errorMessage ?: "Data profil belum tersedia untuk akun ini.",
                        isError = errorMessage != null
                    )
                }

                else -> {
                    ProfileOverviewCard(
                        profile = profile,
                        onEdit = {
                            profileViewModel.clearMessages()
                            showEditDialog = true
                        }
                    )

                    ProfileBmiCard(
                        weight = profile.currentWeight,
                        height = profile.height
                    )

                    ProfileWeightProgressCard(
                        currentWeight = profile.currentWeight,
                        targetWeight = profile.targetWeight,
                        onUpdate = {
                            profileViewModel.clearMessages()
                            showEditDialog = true
                        },
                        onHistory = onNavigateToWeightHistory
                    )

                    ProfileSectionCard(title = "Informasi Personal") {
                        ProfileInfoRow("Email", profile.email)
                        ProfileInfoRow("Umur", "${profile.age} tahun")
                        ProfileInfoRow("Jenis kelamin", profile.sex)
                        ProfileInfoRow("Tinggi badan", "${profile.height} cm")
                        ProfileInfoRow("Tingkat aktivitas", profile.activityLevel)
                    }

                    ProfileSectionCard(title = "Target Kesehatan") {
                        ProfileInfoRow(
                            "Target kalori harian",
                            "${profile.dailyCalorieTarget} kcal"
                        )
                        ProfileInfoRow(
                            "Budget bulanan",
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
                            .height(48.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        if (profileViewModel.isLoggingOut) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(17.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Logout", fontWeight = FontWeight.SemiBold)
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
            title = { Text("Konfirmasi Logout") },
            text = { Text("Yakin ingin keluar dari akun NutriCent?") },
            confirmButton = {
                TextButton(
                    enabled = !profileViewModel.isLoggingOut,
                    onClick = {
                        profileViewModel.logout {
                            showLogoutDialog = false
                            onLogoutSuccess()
                        }
                    }
                ) {
                    Text("Ya, Logout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !profileViewModel.isLoggingOut,
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Batal")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (showEditDialog && profile != null) {
        ProfileEditDialog(
            profile = profile,
            isSaving = isSaving,
            errorMessage = errorMessage,
            onDismiss = {
                if (!isSaving) {
                    showEditDialog = false
                    profileViewModel.clearMessages()
                }
            },
            onSave = { form ->
                profileViewModel.updateProfile(
                    fullName = form.fullName,
                    height = form.height,
                    currentWeight = form.currentWeight,
                    targetWeight = form.targetWeight,
                    age = form.age,
                    sex = form.sex,
                    activityLevel = form.activityLevel,
                    dailyCalorieTarget = form.dailyCalorieTarget,
                    monthlyBudget = form.monthlyBudget
                )
            }
        )
    }
}

// -----------------------------------------------------------------------------
// TOP BAR
// -----------------------------------------------------------------------------

@Composable
private fun ProfileTopBar(onNotificationClick: () -> Unit) {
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
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifikasi",
                    tint = MaterialTheme.colorScheme.nutriDarkGreen
                )
            }
            ThemeSettingsMenu()
        }
    }
}

// -----------------------------------------------------------------------------
// PROFILE OVERVIEW
// -----------------------------------------------------------------------------

@Composable
private fun ProfileOverviewCard(
    profile: UserEntity,
    onEdit: () -> Unit
) {
    val initials = profile.fullName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "N" }

    ProfileWhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(57.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.homeGreenTrack),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = profile.fullName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.nutriDarkGreen
                )
                Text(
                    text = profile.email,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.homeTextSecondary
                )
                Text(
                    text = "🌱 NutriCent Member",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.nutriButtonGreen
                )
            }

            TextButton(
                onClick = onEdit,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Edit",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.nutriButtonGreen
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileOverviewMetric(
                label = "Sekarang",
                value = "${profile.currentWeight} kg",
                modifier = Modifier.weight(1f)
            )
            ProfileOverviewMetric(
                label = "Target",
                value = "${profile.targetWeight} kg",
                modifier = Modifier.weight(1f)
            )
            ProfileOverviewMetric(
                label = "Tinggi",
                value = "${profile.height.toInt()} cm",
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
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.homeGreenSoft)
            .padding(horizontal = 4.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )
    }
}

// -----------------------------------------------------------------------------
// BMI CARD
// -----------------------------------------------------------------------------

@Composable
private fun ProfileBmiCard(
    weight: Double,
    height: Double
) {
    val heightMeter = height / 100.0
    val bmi = if (heightMeter > 0.0) weight / (heightMeter * heightMeter) else 0.0

    // Kategori BMI dewasa umum; bukan diagnosis atau penilaian medis individual.
    val category = when {
        bmi <= 0.0 -> "Belum tersedia"
        bmi < 18.5 -> "Kurang"
        bmi < 23.0 -> "Ideal / Normal"
        bmi < 25.0 -> "Berlebih"
        else -> "Obesitas"
    }

    val progress = ((bmi - 15.0) / 20.0).toFloat().coerceIn(0f, 1f)

    ProfileWhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "◉  Status BMI & Berat Badan",
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Text(
                text = category,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.nutriButtonGreen,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.homeGreenSoft)
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            )
        }

        Spacer(Modifier.height(5.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = if (bmi > 0.0) String.format(Locale.US, "%.1f", bmi) else "--",
                fontSize = 29.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "kg/m²",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.homeTextSecondary,
                modifier = Modifier.padding(bottom = 5.dp)
            )
        }

        Text(
            text = "Rentang ideal BMI dewasa: 18.5 – 22.9",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )

        Spacer(Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(50)),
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
            Text("Kurang", fontSize = 9.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
            Text("Ideal", fontSize = 9.sp, color = MaterialTheme.colorScheme.nutriButtonGreen)
            Text("Berlebih", fontSize = 9.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
            Text("Obesitas", fontSize = 9.sp, color = MaterialTheme.colorScheme.homeTextSecondary)
        }
    }
}

// -----------------------------------------------------------------------------
// WEIGHT PROGRESS
// -----------------------------------------------------------------------------

@Composable
private fun ProfileWeightProgressCard(
    currentWeight: Double,
    targetWeight: Double,
    onUpdate: () -> Unit,
    onHistory: () -> Unit
) {
    val difference = abs(currentWeight - targetWeight)
    val reached = difference < 0.05

    ProfileWhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "⚖  Perjalanan Menuju Target",
                modifier = Modifier.weight(1f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            OutlinedButton(
                onClick = onHistory,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.nutriButtonGreen.copy(alpha = 0.35f)
                ),
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.homeGreenSoft,
                    contentColor = MaterialTheme.colorScheme.nutriDarkGreen
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.nutriButtonGreen
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Riwayat Berat",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = if (reached) "Target berat badan tercapai! 🎉"
            else "${difference.formatWeight()} kg lagi menuju target",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )

        Spacer(Modifier.height(2.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Awal: ${currentWeight.formatWeight()} kg",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.homeTextSecondary
            )
            Text(
                text = "Target: ${targetWeight.formatWeight()} kg",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.homeTextSecondary
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onUpdate,
            modifier = Modifier
                .fillMaxWidth()
                .height(43.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.nutriButtonGreen
            ),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            Text(
                text = "Update Data Profil",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun Double.formatWeight(): String = String.format(Locale.US, "%.1f", this)

// -----------------------------------------------------------------------------
// PERSONAL / HEALTH INFORMATION
// -----------------------------------------------------------------------------

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    ProfileWhiteCard {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.homeTextSecondary
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.nutriDarkGreen
        )
    }
}

// -----------------------------------------------------------------------------
// CENTY CARD
// -----------------------------------------------------------------------------

@Composable
private fun ProfileCentyCard(
    currentWeight: Double,
    targetWeight: Double
) {
    val message = when {
        abs(currentWeight - targetWeight) < 0.05 ->
            "Hebat! Target berat badanmu sudah tercapai. Tetap jaga pola hidup sehat, ya!"
        currentWeight > targetWeight ->
            "Jangan terburu-buru! Perubahan kecil dan konsisten akan membantumu mencapai target."
        else ->
            "Tetap semangat! Pertahankan pola makan bergizi dan aktivitas sehatmu."
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.homeGreenSoft)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.nutriBorderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "🌱 Centy says:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
            Spacer(Modifier.height(7.dp))
            Text(
                text = message,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.nutriDarkGreen,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.nutriBorderColor,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp)
            )
        }

        Spacer(Modifier.width(8.dp))

        Image(
            painter = painterResource(R.drawable.maskot_nutricent),
            contentDescription = "Maskot Centy",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(76.dp)
        )
    }
}

// -----------------------------------------------------------------------------
// SHARED CARD / MESSAGE
// -----------------------------------------------------------------------------

@Composable
private fun ProfileWhiteCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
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
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.homeGreenSoft
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.nutriBorderColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(13.dp),
            fontSize = 11.sp,
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.nutriDarkGreen
        )
    }
}

// -----------------------------------------------------------------------------
// EDIT PROFILE DIALOG (existing functionality retained)
// -----------------------------------------------------------------------------

private data class ProfileFormData(
    val fullName: String,
    val height: Double,
    val currentWeight: Double,
    val targetWeight: Double,
    val age: Int,
    val sex: String,
    val activityLevel: String,
    val dailyCalorieTarget: Int,
    val monthlyBudget: Long
)

@Composable
private fun ProfileEditDialog(
    profile: UserEntity,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (ProfileFormData) -> Unit
) {
    var fullName by remember(profile) { mutableStateOf(profile.fullName) }
    var height by remember(profile) { mutableStateOf(profile.height.toString()) }
    var currentWeight by remember(profile) { mutableStateOf(profile.currentWeight.toString()) }
    var targetWeight by remember(profile) { mutableStateOf(profile.targetWeight.toString()) }
    var age by remember(profile) { mutableStateOf(profile.age.toString()) }
    var sex by remember(profile) { mutableStateOf(profile.sex) }
    var activityLevel by remember(profile) { mutableStateOf(profile.activityLevel) }
    var dailyCalorieTarget by remember(profile) {
        mutableStateOf(profile.dailyCalorieTarget.toString())
    }
    var monthlyBudget by remember(profile) { mutableStateOf(profile.monthlyBudget.toString()) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Edit Profil", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileEditField("Nama lengkap", fullName, { fullName = it })
                ProfileEditField(
                    "Tinggi badan (cm)", height, { height = it }, KeyboardType.Decimal
                )
                ProfileEditField(
                    "Berat sekarang (kg)", currentWeight,
                    { currentWeight = it }, KeyboardType.Decimal
                )
                ProfileEditField(
                    "Target berat (kg)", targetWeight,
                    { targetWeight = it }, KeyboardType.Decimal
                )
                ProfileEditField("Umur (tahun)", age, { age = it }, KeyboardType.Number)
                ProfileEditField("Jenis kelamin", sex, { sex = it })
                ProfileEditField("Tingkat aktivitas", activityLevel, { activityLevel = it })
                ProfileEditField(
                    "Target kalori harian (kcal)", dailyCalorieTarget,
                    { dailyCalorieTarget = it }, KeyboardType.Number
                )
                ProfileEditField(
                    "Budget bulanan (Rp)", monthlyBudget,
                    { monthlyBudget = it }, KeyboardType.Number
                )

                Text(
                    text = "Email: ${profile.email} (tidak dapat diubah dari halaman ini)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                (localError ?: errorMessage)?.let {
                    Text(
                        text = it,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedHeight = height.trim().replace(',', '.').toDoubleOrNull()
                    val parsedCurrentWeight = currentWeight.trim().replace(',', '.').toDoubleOrNull()
                    val parsedTargetWeight = targetWeight.trim().replace(',', '.').toDoubleOrNull()
                    val parsedAge = age.trim().toIntOrNull()
                    val parsedCalories = dailyCalorieTarget.trim().toIntOrNull()
                    val parsedBudget = monthlyBudget.trim().toLongOrNull()

                    if (
                        fullName.isBlank() || parsedHeight == null || parsedHeight <= 0.0 ||
                        parsedCurrentWeight == null || parsedCurrentWeight <= 0.0 ||
                        parsedTargetWeight == null || parsedTargetWeight <= 0.0 ||
                        parsedAge == null || parsedAge <= 0 ||
                        parsedCalories == null || parsedCalories <= 0 ||
                        parsedBudget == null || parsedBudget < 0L
                    ) {
                        localError = "Periksa kembali data yang dimasukkan."
                    } else {
                        localError = null
                        onSave(
                            ProfileFormData(
                                fullName = fullName.trim(),
                                height = parsedHeight,
                                currentWeight = parsedCurrentWeight,
                                targetWeight = parsedTargetWeight,
                                age = parsedAge,
                                sex = sex,
                                activityLevel = activityLevel,
                                dailyCalorieTarget = parsedCalories,
                                monthlyBudget = parsedBudget
                            )
                        )
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.nutriButtonGreen
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Batal")
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun ProfileEditField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
}

// -----------------------------------------------------------------------------
// FORMATTER
// -----------------------------------------------------------------------------

private fun formatRupiah(amount: Long): String {
    val formatted = amount.toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
    return "Rp$formatted"
}
