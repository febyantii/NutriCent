package com.nutricent.app.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.repositories.UserRepository
import com.nutricent.app.data.workers.SyncScheduler
import com.nutricent.app.util.HealthTargetCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * ViewModel untuk halaman Profile.
 * Semua pembacaan/perubahan profil lewat UserRepository (Room local-first).
 * Perubahan dijadwalkan untuk disinkronkan ke Supabase melalui SyncScheduler.
 */
class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userRepository: UserRepository =
        DatabaseModule.provideUserRepository(application)
    private val authRepository = AuthRepository()

    private var activeUserId: String? = null
    private var profileJob: Job? = null

    var profile by mutableStateOf<UserEntity?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var isLoggingOut by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    /** Panggil setelah pengguna berhasil login atau session dipulihkan. */
    fun onUserAuthenticated() {
        val userId = authRepository.currentUserId()

        if (userId.isNullOrBlank()) {
            errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
            profile = null
            return
        }

        if (activeUserId == userId && profileJob?.isActive == true) return

        activeUserId = userId
        profileJob?.cancel()
        isLoading = true
        errorMessage = null

        profileJob = viewModelScope.launch {
            try {
                userRepository.getUser(userId).collect { user ->
                    profile = user
                    isLoading = false
                }
            } catch (exception: Exception) {
                isLoading = false
                errorMessage = exception.message ?: "Gagal mengambil profil pengguna."
            }
        }
    }

    /**
     * Memperbarui profil yang sedang login.
     * Email dan ID tidak diubah dari sini; email terkait dengan akun autentikasi.
     */
    fun updateProfile(
        fullName: String,
        height: Double,
        currentWeight: Double,
        targetWeight: Double,
        age: Int,
        sex: String,
        activityLevel: String,
        monthlyBudget: Long
    ) {
        val userId = activeUserId ?: authRepository.currentUserId()
        val currentProfile = profile

        if (userId.isNullOrBlank()) {
            errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
            return
        }

        if (currentProfile == null || currentProfile.id != userId) {
            errorMessage = "Data profil belum tersedia. Tunggu sampai profil selesai dimuat."
            return
        }

        val validationError = validateProfile(
            fullName = fullName,
            height = height,
            currentWeight = currentWeight,
            targetWeight = targetWeight,
            age = age,
            sex = sex,
            activityLevel = activityLevel,
            monthlyBudget = monthlyBudget
        )

        if (validationError != null) {
            errorMessage = validationError
            successMessage = null
            return
        }

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            successMessage = null

            try {
                val updatedProfile = currentProfile.copy(
                    fullName = fullName.trim(),
                    height = height,
                    currentWeight = currentWeight,
                    targetWeight = targetWeight,
                    age = age,
                    sex = sex,
                    activityLevel = activityLevel,
                    dailyCalorieTarget = HealthTargetCalculator.calculate(
                        currentWeightKg = currentWeight,
                        targetWeightKg = targetWeight,
                        heightCm = height,
                        ageYears = age,
                        sex = sex,
                        activityLevel = activityLevel
                    ).targetCalories,
                    monthlyBudget = monthlyBudget
                )

                // Repository mengatur updatedAt dan syncStatus = PENDING.
                userRepository.updateUser(updatedProfile)

                SyncScheduler.scheduleOneTimeSync(
                    context = getApplication<Application>(),
                    userId = userId
                )

                successMessage = "Profil berhasil diperbarui."
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Gagal memperbarui profil. Silakan coba lagi."
            } finally {
                isSaving = false
            }
        }
    }

    /** Mengakhiri sesi Supabase setelah pengguna menyetujui konfirmasi Logout. */
    fun logout(onLogoutSuccess: () -> Unit) {
        if (isLoggingOut) return

        viewModelScope.launch {
            isLoggingOut = true
            errorMessage = null
            successMessage = null

            try {
                authRepository.logout(getApplication<Application>())

                // Hentikan pengamatan profil akun lama dan bersihkan state lokal UI.
                profileJob?.cancel()
                profileJob = null
                activeUserId = null
                profile = null
                isLoading = false

                onLogoutSuccess()
            } catch (exception: Exception) {
                errorMessage = exception.message
                    ?: "Logout gagal. Periksa koneksi internet dan coba lagi."
            } finally {
                isLoggingOut = false
            }
        }
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    private fun validateProfile(
        fullName: String,
        height: Double,
        currentWeight: Double,
        targetWeight: Double,
        age: Int,
        sex: String,
        activityLevel: String,
        monthlyBudget: Long
    ): String? {
        if (fullName.isBlank()) return "Nama lengkap tidak boleh kosong."
        if (!height.isFinite() || height !in 50.0..250.0) {
            return "Tinggi badan harus antara 50 dan 250 cm."
        }
        if (!currentWeight.isFinite() || currentWeight !in 20.0..400.0) {
            return "Berat badan harus antara 20 dan 400 kg."
        }
        if (!targetWeight.isFinite() || targetWeight !in 20.0..400.0) {
            return "Target berat badan harus antara 20 dan 400 kg."
        }
        if (age !in 1..120) return "Umur harus antara 1 dan 120 tahun."
        if (sex.isBlank()) return "Jenis kelamin harus dipilih."
        if (activityLevel.isBlank()) return "Tingkat aktivitas harus dipilih."
        if (monthlyBudget < 0L) return "Budget bulanan tidak boleh negatif."
        return null
    }
}
