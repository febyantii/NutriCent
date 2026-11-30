package com.nutricent.app.ui.screens.profile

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import com.nutricent.app.ui.components.AppBottomBar
import com.nutricent.app.ui.components.BottomTab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

/**
 * Halaman profil pengguna.
 * Data dibaca dan diperbarui melalui ProfileViewModel; Composable tidak mengakses Room/Supabase.
 * AppNavHost nantinya mengoper instance ProfileViewModel ke screen ini.
 */
@Composable
fun ProfileScreen(
    profileViewModel: ProfileViewModel,
    onNavigateToHome: () -> Unit = {},
    onNavigateToJournal: () -> Unit = {},
    onNavigateToScanner: () -> Unit = {},
    onNavigateToWeightHistory: () -> Unit = {},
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
        containerColor = MaterialTheme.colorScheme.surface,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            AppBottomBar(
                selected = BottomTab.PROFILE,
                onHomeClick = onNavigateToHome,
                onJournalClick = onNavigateToJournal,
                onScanClick = onNavigateToScanner,
                onComingSoon = {
                    onComingSoon()
                    scope.launch {
                        snackbarHostState.showSnackbar("Segera Hadir")
                    }
                },
                onProfileClick = {}
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.surface)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Profil Saya",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Kelola informasi diri dan target kesehatanmu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            when {
                isLoading && profile == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                profile == null -> {
                    ProfileMessageCard(
                        message = errorMessage
                            ?: "Data profil belum tersedia untuk akun ini."
                    )
                }

                else -> {
                    ProfileIdentityCard(profile = profile)

                    Button(
                        onClick = {
                            profileViewModel.clearMessages()
                            showEditDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 13.dp)
                    ) {
                        Text("Edit Profil", fontWeight = FontWeight.SemiBold)
                    }

                    errorMessage?.let {
                        ProfileMessageCard(message = it, isError = true)
                    }
                    successMessage?.let {
                        ProfileMessageCard(message = it, isError = false)
                    }

                    ProfileSectionCard(title = "Informasi Personal") {
                        ProfileInfoRow("Email", profile.email)
                        ProfileInfoRow("Umur", "${profile.age} tahun")
                        ProfileInfoRow("Jenis kelamin", profile.sex)
                        ProfileInfoRow("Tinggi badan", "${profile.height} cm")
                        ProfileInfoRow("Tingkat aktivitas", profile.activityLevel)
                    }

                    ProfileSectionCard(title = "Target Kesehatan") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileMetricCard(
                                label = "Berat sekarang",
                                value = "${profile.currentWeight} kg",
                                modifier = Modifier.weight(1f)
                            )
                            ProfileMetricCard(
                                label = "Target berat",
                                value = "${profile.targetWeight} kg",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        ProfileInfoRow(
                            label = "Target kalori harian",
                            value = "${profile.dailyCalorieTarget} kcal"
                        )
                        ProfileInfoRow(
                            label = "Budget bulanan",
                            value = formatRupiah(profile.monthlyBudget)
                        )
                    }

                    Button(
                        onClick = onNavigateToWeightHistory,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 13.dp)
                    ) {
                        Text("Lihat Riwayat Berat Badan", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Button(
                onClick = { showLogoutDialog = true },
                enabled = !profileViewModel.isLoggingOut,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                contentPadding = PaddingValues(vertical = 13.dp)
            ) {
                if (profileViewModel.isLoggingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onError
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text("Logout", fontWeight = FontWeight.SemiBold)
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

@Composable
private fun ProfileIdentityCard(profile: UserEntity) {
    val initials = profile.fullName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "N" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = profile.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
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
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ProfileMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun ProfileMessageCard(
    message: String,
    isError: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
        )
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(14.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onSecondaryContainer
            }
        )
    }
}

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
    var dailyCalorieTarget by remember(profile) { mutableStateOf(profile.dailyCalorieTarget.toString()) }
    var monthlyBudget by remember(profile) { mutableStateOf(profile.monthlyBudget.toString()) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Profil",
                fontWeight = FontWeight.Bold
            )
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
                ProfileEditField("Tinggi badan (cm)", height, { height = it }, KeyboardType.Decimal)
                ProfileEditField("Berat sekarang (kg)", currentWeight, { currentWeight = it }, KeyboardType.Decimal)
                ProfileEditField("Target berat (kg)", targetWeight, { targetWeight = it }, KeyboardType.Decimal)
                ProfileEditField("Umur (tahun)", age, { age = it }, KeyboardType.Number)
                ProfileEditField("Jenis kelamin", sex, { sex = it })
                ProfileEditField("Tingkat aktivitas", activityLevel, { activityLevel = it })
                ProfileEditField("Target kalori harian (kcal)", dailyCalorieTarget, { dailyCalorieTarget = it }, KeyboardType.Number)
                ProfileEditField("Budget bulanan (Rp)", monthlyBudget, { monthlyBudget = it }, KeyboardType.Number)

                Text(
                    text = "Email: ${profile.email} (tidak dapat diubah dari halaman ini)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                (localError ?: errorMessage)?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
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

                    if (parsedHeight == null || parsedCurrentWeight == null ||
                        parsedTargetWeight == null || parsedAge == null ||
                        parsedCalories == null || parsedBudget == null
                    ) {
                        localError = "Periksa kembali angka yang dimasukkan."
                    } else {
                        localError = null
                        onSave(
                            ProfileFormData(
                                fullName = fullName,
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
                enabled = !isSaving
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
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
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

private fun formatRupiah(amount: Long): String {
    return "Rp" + amount.toString().reversed().chunked(3).joinToString(".").reversed()
}
