package com.nutricent.app.ui.screens.profile

import android.content.Context
import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.ui.theme.homeGreenSoft
import com.nutricent.app.ui.theme.homeGreenTrack
import com.nutricent.app.ui.theme.homeTextSecondary
import com.nutricent.app.ui.theme.nutriBorderColor
import com.nutricent.app.ui.theme.nutriButtonGreen
import com.nutricent.app.ui.theme.nutriDarkGreen
import com.nutricent.app.ui.theme.nutriScreenBackground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

private object AccountConfig {
    const val AVATAR_DIR_NAME = "profile_avatars"
    const val AVATAR_FILE_PREFIX = "avatar_"
    const val AVATAR_FILE_EXTENSION = ".jpg"
    const val TEMP_FILE_SUFFIX = ".tmp"
    const val ID_SANITIZE_PATTERN = "[^a-zA-Z0-9_-]"
    const val ID_SANITIZE_REPLACEMENT = "_"
    const val WHITESPACE_SPLIT_PATTERN = "\\s+"
    const val EMPTY_STRING = ""

    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_INITIALS = 2
    const val FALLBACK_INITIAL = "?"
    const val PASSWORD_MASK_CHAR = "•"
    const val PASSWORD_MASK_COUNT = 8
    const val EMPTY_BYTE_SIZE = 0L
    const val ZERO_TIMESTAMP = 0L
    const val DIVIDER_ALPHA = 0.5f
}

private object AccountCopy {
    const val SCREEN_TITLE = "Pengaturan Akun"
    const val ACTION_BACK = "Kembali"
    const val ACTION_SAVE = "Simpan"
    const val ACTION_SAVE_CHANGES = "Simpan Perubahan Akun"
    const val ACTION_APPLY = "Terapkan"
    const val ACTION_CANCEL = "Batal"
    const val ACTION_REMOVE_AVATAR = "Hapus Foto Profil"

    const val SECTION_IDENTITY = "Identitas Akun"
    const val SECTION_SECURITY = "Keamanan & Autentikasi"

    const val LABEL_FULL_NAME = "Nama Lengkap"
    const val LABEL_EMAIL = "Alamat Email"
    const val LABEL_NEW_EMAIL = "Alamat Email Baru"
    const val LABEL_PASSWORD = "Kata Sandi"
    const val LABEL_NEW_PASSWORD = "Kata Sandi Baru"
    const val LABEL_CONFIRM_PASSWORD = "Ulangi Kata Sandi Baru"
    const val LABEL_ACCOUNT_STATUS = "Status Akun"

    const val VALUE_PASSWORD_PENDING = "Sandi baru siap disimpan"
    const val VALUE_ACCOUNT_VERIFIED = "Terverifikasi"

    const val MODAL_TITLE_NAME = "Ubah Nama Lengkap"
    const val MODAL_TITLE_EMAIL = "Ubah Alamat Email"
    const val MODAL_TITLE_PASSWORD = "Buat Kata Sandi Baru"
    const val EMAIL_VERIFICATION_NOTE = "Tautan verifikasi akan dikirim ke email baru setelah disimpan."
    const val HEALTH_TARGET_INFO_NOTE = "Untuk mengubah data berat badan, tinggi, atau target kalori, gunakan tombol \"Update Data Kesehatan & Target\" di halaman Profil."

    const val ERR_LOAD_AVATAR = "Gagal memuat gambar profil."
    const val ERR_EMPTY_NAME = "Nama lengkap tidak boleh kosong."
    const val ERR_EMPTY_NAME_SHORT = "Nama tidak boleh kosong."
    const val ERR_INVALID_EMAIL = "Format alamat email tidak valid."
    const val ERR_INVALID_EMAIL_SHORT = "Format email tidak valid."
    const val ERR_PASSWORD_MISMATCH = "Konfirmasi kata sandi tidak sama."

    const val CD_AVATAR = "Foto Profil"
    const val CD_CHANGE_AVATAR = "Ubah Foto Profil"
    const val CD_SHOW_PASSWORD = "Tampilkan sandi"
    const val CD_HIDE_PASSWORD = "Sembunyikan sandi"

    fun minPasswordError(minLength: Int): String =
        "Kata sandi minimal $minLength karakter."

    fun changeFieldContentDescription(label: String): String =
        "Ubah $label"
}

private enum class AccountEditField {
    NONE, NAME, EMAIL, PASSWORD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAccountScreen(
    profile: UserEntity,
    isSaving: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onSaveAccount: (fullName: String, email: String, newPassword: String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val userKey = profile.id.toString()

    var fullName by remember(profile.id, profile.fullName) { mutableStateOf(profile.fullName) }
    var email by remember(profile.id, profile.email) { mutableStateOf(profile.email) }
    var newPassword by remember(profile.id) { mutableStateOf(AccountConfig.EMPTY_STRING) }
    var activeField by remember { mutableStateOf(AccountEditField.NONE) }
    var localError by remember { mutableStateOf<String?>(null) }
    var isProcessingAvatar by remember { mutableStateOf(false) }

    val savedAvatarFile = remember(profile.id) {
        getProfileAvatarFile(context, userKey)
    }
    var selectedPhotoUri by remember(profile.id) { mutableStateOf<Uri?>(null) }
    var avatarVersion by remember(profile.id) {
        mutableLongStateOf(
            if (savedAvatarFile.exists()) savedAvatarFile.lastModified() else AccountConfig.ZERO_TIMESTAMP
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingAvatar = true
            coroutineScope.launch {
                val saved = saveProfileAvatarFromUri(context, userKey, uri)
                if (saved != null) {
                    selectedPhotoUri = Uri.fromFile(saved)
                    avatarVersion = saved.lastModified().takeIf { it > AccountConfig.ZERO_TIMESTAMP }
                        ?: System.currentTimeMillis()
                    localError = null
                } else {
                    localError = AccountCopy.ERR_LOAD_AVATAR
                }
                isProcessingAvatar = false
            }
        }
    }

    val hasAvatar = selectedPhotoUri != null || savedAvatarFile.exists()

    val trimmedFullName = fullName.trim()
    val trimmedEmail = email.trim()

    val hasChanges = trimmedFullName != profile.fullName.trim() ||
            trimmedEmail != profile.email.trim() ||
            newPassword.isNotEmpty()

    val initials = remember(trimmedFullName) {
        buildInitials(trimmedFullName)
    }

    fun validateAndSubmit() {
        when {
            trimmedFullName.isBlank() -> {
                localError = AccountCopy.ERR_EMPTY_NAME
            }
            trimmedEmail.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> {
                localError = AccountCopy.ERR_INVALID_EMAIL
            }
            newPassword.isNotEmpty() && newPassword.length < AccountConfig.MIN_PASSWORD_LENGTH -> {
                localError = AccountCopy.minPasswordError(AccountConfig.MIN_PASSWORD_LENGTH)
            }
            else -> {
                localError = null
                onSaveAccount(trimmedFullName, trimmedEmail, newPassword)
            }
        }
    }

    val isBusy = isSaving || isProcessingAvatar

    Scaffold(
        containerColor = MaterialTheme.colorScheme.nutriScreenBackground,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.nutriScreenBackground
                ),
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !isBusy) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = AccountCopy.ACTION_BACK,
                            tint = MaterialTheme.colorScheme.nutriDarkGreen
                        )
                    }
                },
                title = {
                    Text(
                        text = AccountCopy.SCREEN_TITLE,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )
                },
                actions = {
                    TextButton(
                        enabled = !isBusy && hasChanges,
                        onClick = { validateAndSubmit() }
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.nutriButtonGreen
                            )
                        } else {
                            Text(
                                text = AccountCopy.ACTION_SAVE,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (hasChanges) {
                                    MaterialTheme.colorScheme.nutriButtonGreen
                                } else {
                                    MaterialTheme.colorScheme.homeTextSecondary
                                }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.homeGreenSoft)
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.nutriBorderColor,
                        shape = MaterialTheme.shapes.large
                    )
                    .padding(vertical = 24.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.homeGreenTrack)
                                .border(
                                    width = 3.dp,
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = CircleShape
                                )
                                .clickable(enabled = !isBusy) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (hasAvatar) {
                                val cacheKey = "${AccountConfig.AVATAR_FILE_PREFIX}${userKey}_$avatarVersion"
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(selectedPhotoUri ?: savedAvatarFile)
                                        .memoryCacheKey(cacheKey)
                                        .diskCacheKey(cacheKey)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = AccountCopy.CD_AVATAR,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.nutriDarkGreen
                                )
                            }
                        }

                        Surface(
                            onClick = {
                                if (!isBusy) {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                }
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.nutriButtonGreen,
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = AccountCopy.CD_CHANGE_AVATAR,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    if (hasAvatar) {
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            enabled = !isBusy,
                            onClick = {
                                isProcessingAvatar = true
                                coroutineScope.launch {
                                    deleteProfileAvatar(savedAvatarFile)
                                    selectedPhotoUri = null
                                    avatarVersion = AccountConfig.ZERO_TIMESTAMP
                                    isProcessingAvatar = false
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = AccountCopy.ACTION_REMOVE_AVATAR,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = fullName.ifBlank { profile.fullName },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.nutriDarkGreen
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.homeTextSecondary
                    )
                }
            }

            AccountSettingsSection(title = AccountCopy.SECTION_IDENTITY) {
                AccountSettingRow(
                    icon = Icons.Default.Person,
                    label = AccountCopy.LABEL_FULL_NAME,
                    value = fullName,
                    enabled = !isBusy,
                    onClick = { activeField = AccountEditField.NAME }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.nutriBorderColor.copy(alpha = AccountConfig.DIVIDER_ALPHA))
                AccountSettingRow(
                    icon = Icons.Default.Email,
                    label = AccountCopy.LABEL_EMAIL,
                    value = email,
                    enabled = !isBusy,
                    onClick = { activeField = AccountEditField.EMAIL }
                )
            }

            AccountSettingsSection(title = AccountCopy.SECTION_SECURITY) {
                val maskedPassword = AccountConfig.PASSWORD_MASK_CHAR.repeat(AccountConfig.PASSWORD_MASK_COUNT)
                AccountSettingRow(
                    icon = Icons.Default.Lock,
                    label = AccountCopy.LABEL_PASSWORD,
                    value = if (newPassword.isNotEmpty()) AccountCopy.VALUE_PASSWORD_PENDING else maskedPassword,
                    enabled = !isBusy,
                    onClick = { activeField = AccountEditField.PASSWORD }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.nutriBorderColor.copy(alpha = AccountConfig.DIVIDER_ALPHA))
                AccountSettingRow(
                    icon = Icons.Default.VerifiedUser,
                    label = AccountCopy.LABEL_ACCOUNT_STATUS,
                    value = AccountCopy.VALUE_ACCOUNT_VERIFIED,
                    enabled = false,
                    showArrow = false,
                    onClick = {}
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.homeGreenSoft,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = AccountCopy.HEALTH_TARGET_INFO_NOTE,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.nutriDarkGreen,
                    modifier = Modifier.padding(14.dp)
                )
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

            if (hasChanges) {
                Button(
                    onClick = { validateAndSubmit() },
                    enabled = !isBusy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.nutriButtonGreen
                    )
                ) {
                    Text(
                        text = AccountCopy.ACTION_SAVE_CHANGES,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    if (activeField != AccountEditField.NONE) {
        SingleFieldEditModal(
            field = activeField,
            initialName = fullName,
            initialEmail = email,
            onDismiss = { activeField = AccountEditField.NONE },
            onConfirmName = {
                fullName = it
                localError = null
                activeField = AccountEditField.NONE
            },
            onConfirmEmail = {
                email = it
                localError = null
                activeField = AccountEditField.NONE
            },
            onConfirmPassword = {
                newPassword = it
                localError = null
                activeField = AccountEditField.NONE
            }
        )
    }
}

private fun buildInitials(rawName: String): String {
    val parts = rawName.trim().split(Regex(AccountConfig.WHITESPACE_SPLIT_PATTERN))
        .filter { it.isNotBlank() }
    if (parts.isEmpty()) return AccountConfig.FALLBACK_INITIAL
    return parts.take(AccountConfig.MAX_INITIALS)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString(AccountConfig.EMPTY_STRING)
        .ifBlank { AccountConfig.FALLBACK_INITIAL }
}

private fun getProfileAvatarFile(context: Context, userId: String): File {
    val sanitizedId = userId.replace(
        Regex(AccountConfig.ID_SANITIZE_PATTERN),
        AccountConfig.ID_SANITIZE_REPLACEMENT
    )
    val dir = File(context.filesDir, AccountConfig.AVATAR_DIR_NAME)
    if (!dir.exists()) {
        dir.mkdirs()
    }
    return File(dir, "${AccountConfig.AVATAR_FILE_PREFIX}${sanitizedId}${AccountConfig.AVATAR_FILE_EXTENSION}")
}

private suspend fun saveProfileAvatarFromUri(
    context: Context,
    userId: String,
    uri: Uri
): File? = withContext(Dispatchers.IO) {
    try {
        val targetFile = getProfileAvatarFile(context, userId)
        val tempFile = File(targetFile.parentFile, "${targetFile.name}${AccountConfig.TEMP_FILE_SUFFIX}")
        val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
        inputStream.use { input ->
            FileOutputStream(tempFile).use { output ->
                input.copyTo(output)
            }
        }
        if (tempFile.exists() && tempFile.length() > AccountConfig.EMPTY_BYTE_SIZE) {
            if (targetFile.exists()) {
                targetFile.delete()
            }
            if (tempFile.renameTo(targetFile)) targetFile else tempFile
        } else {
            tempFile.delete()
            null
        }
    } catch (_: Exception) {
        null
    }
}

private suspend fun deleteProfileAvatar(file: File) = withContext(Dispatchers.IO) {
    try {
        if (file.exists()) {
            file.delete()
        }
    } catch (_: Exception) {
        // Abaikan jika gagal menghapus file sementara
    }
}

@Composable
private fun AccountSettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.homeTextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun AccountSettingRow(
    icon: ImageVector,
    label: String,
    value: String,
    enabled: Boolean = true,
    showArrow: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled && showArrow, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.homeGreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.nutriButtonGreen,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.homeTextSecondary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
        }

        if (showArrow) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = AccountCopy.changeFieldContentDescription(label),
                tint = MaterialTheme.colorScheme.homeTextSecondary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SingleFieldEditModal(
    field: AccountEditField,
    initialName: String,
    initialEmail: String,
    onDismiss: () -> Unit,
    onConfirmName: (String) -> Unit,
    onConfirmEmail: (String) -> Unit,
    onConfirmPassword: (String) -> Unit
) {
    var input by remember(field) {
        mutableStateOf(
            when (field) {
                AccountEditField.NAME -> initialName
                AccountEditField.EMAIL -> initialEmail
                AccountEditField.PASSWORD, AccountEditField.NONE -> AccountConfig.EMPTY_STRING
            }
        )
    }
    var confirmInput by remember(field) { mutableStateOf(AccountConfig.EMPTY_STRING) }
    var showPassword by remember(field) { mutableStateOf(false) }
    var error by remember(field) { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.nutriButtonGreen,
        focusedLabelColor = MaterialTheme.colorScheme.nutriButtonGreen,
        cursorColor = MaterialTheme.colorScheme.nutriButtonGreen
    )

    val titleText = when (field) {
        AccountEditField.NAME -> AccountCopy.MODAL_TITLE_NAME
        AccountEditField.EMAIL -> AccountCopy.MODAL_TITLE_EMAIL
        AccountEditField.PASSWORD -> AccountCopy.MODAL_TITLE_PASSWORD
        AccountEditField.NONE -> AccountConfig.EMPTY_STRING
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.nutriDarkGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (field) {
                    AccountEditField.NAME -> {
                        OutlinedTextField(
                            value = input,
                            onValueChange = {
                                input = it
                                error = null
                            },
                            label = { Text(AccountCopy.LABEL_FULL_NAME, style = MaterialTheme.typography.labelMedium) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    AccountEditField.EMAIL -> {
                        OutlinedTextField(
                            value = input,
                            onValueChange = {
                                input = it
                                error = null
                            },
                            label = { Text(AccountCopy.LABEL_NEW_EMAIL, style = MaterialTheme.typography.labelMedium) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = MaterialTheme.shapes.medium,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = AccountCopy.EMAIL_VERIFICATION_NOTE,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.homeTextSecondary
                        )
                    }
                    AccountEditField.PASSWORD -> {
                        OutlinedTextField(
                            value = input,
                            onValueChange = {
                                input = it
                                error = null
                            },
                            label = { Text(AccountCopy.LABEL_NEW_PASSWORD, style = MaterialTheme.typography.labelMedium) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (showPassword) AccountCopy.CD_HIDE_PASSWORD else AccountCopy.CD_SHOW_PASSWORD
                                    )
                                }
                            },
                            shape = MaterialTheme.shapes.medium,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = confirmInput,
                            onValueChange = {
                                confirmInput = it
                                error = null
                            },
                            label = { Text(AccountCopy.LABEL_CONFIRM_PASSWORD, style = MaterialTheme.typography.labelMedium) },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = MaterialTheme.shapes.medium,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    AccountEditField.NONE -> Unit
                }

                error?.let {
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
                    val trimmed = input.trim()
                    when (field) {
                        AccountEditField.NAME -> {
                            if (trimmed.isBlank()) error = AccountCopy.ERR_EMPTY_NAME_SHORT
                            else onConfirmName(trimmed)
                        }
                        AccountEditField.EMAIL -> {
                            if (trimmed.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
                                error = AccountCopy.ERR_INVALID_EMAIL_SHORT
                            } else {
                                onConfirmEmail(trimmed)
                            }
                        }
                        AccountEditField.PASSWORD -> {
                            when {
                                input.length < AccountConfig.MIN_PASSWORD_LENGTH -> {
                                    error = AccountCopy.minPasswordError(AccountConfig.MIN_PASSWORD_LENGTH)
                                }
                                input != confirmInput -> {
                                    error = AccountCopy.ERR_PASSWORD_MISMATCH
                                }
                                else -> onConfirmPassword(input)
                            }
                        }
                        AccountEditField.NONE -> Unit
                    }
                },
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.nutriButtonGreen
                )
            ) {
                Text(AccountCopy.ACTION_APPLY, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.nutriBorderColor)
            ) {
                Text(AccountCopy.ACTION_CANCEL, style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}