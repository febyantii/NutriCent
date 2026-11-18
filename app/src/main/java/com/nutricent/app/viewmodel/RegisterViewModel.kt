
package com.nutricent.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.nutricent.app.data.model.SignUpProfile
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.repositories.SignUpResult
import com.nutricent.app.util.Validators

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

import android.util.Log

class RegisterViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    // ACCOUNT
    var fullName by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var confirmPassword by mutableStateOf("")
        private set

    // PROFILE
    var height by mutableStateOf("")
        private set

    var currentWeight by mutableStateOf("")
        private set

    var targetWeight by mutableStateOf("")
        private set

    var age by mutableStateOf("")
        private set

    var sex by mutableStateOf("")
        private set

    var activityLevel by mutableStateOf("")
        private set

    var monthlyBudget by mutableStateOf("")
        private set

    // UI STATE
    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    fun setInitialEmail(value: String) {
        if (email.isBlank() && value.isNotBlank()) {
            email = value
        }
    }

    private fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    // INPUT EVENTS

    fun onFullNameChange(value: String) {
        fullName = value
        clearMessages()
    }

    fun onEmailChange(value: String) {
        email = value
        clearMessages()
    }

    fun onPasswordChange(value: String) {
        password = value
        clearMessages()
    }

    fun onConfirmPasswordChange(value: String) {
        confirmPassword = value
        clearMessages()
    }

    fun onHeightChange(value: String) {
        height = value
            .filter { it.isDigit() || it == '.' || it == ',' }
        clearMessages()
    }

    fun onCurrentWeightChange(value: String) {
        currentWeight = value
            .filter { it.isDigit() || it == '.' || it == ',' }
        clearMessages()
    }

    fun onTargetWeightChange(value: String) {
        targetWeight = value
            .filter { it.isDigit() || it == '.' || it == ',' }
        clearMessages()
    }

    fun onAgeChange(value: String) {
        age = value.filter { it.isDigit() }
        clearMessages()
    }

    fun onSexChange(value: String) {
        sex = value
        clearMessages()
    }

    fun onActivityLevelChange(value: String) {
        activityLevel = value
        clearMessages()
    }

    fun onMonthlyBudgetChange(value: String) {
        monthlyBudget = value.filter { it.isDigit() }
        clearMessages()
    }

    // REGISTER

    fun register(
        onSuccess: () -> Unit
    ) {

        if (isLoading) return

        clearMessages()

        // VALIDATION

        if (fullName.isBlank()) {
            errorMessage = "Nama lengkap wajib diisi."
            return
        }

        Validators.validateEmail(email)?.let {
            errorMessage = it
            return
        }

        Validators.validatePassword(password)?.let {
            errorMessage = it
            return
        }

        if (confirmPassword != password) {
            errorMessage = "Konfirmasi password tidak cocok."
            return
        }

        val heightValue = height.replace(',', '.').toDoubleOrNull()
        val weightValue = currentWeight.replace(',', '.').toDoubleOrNull()
        val targetValue = targetWeight.replace(',', '.').toDoubleOrNull()
        val ageValue = age.toIntOrNull()
        val budgetValue = monthlyBudget.toLongOrNull()

        if (heightValue == null || heightValue <= 0) {
            errorMessage = "Tinggi badan tidak valid."
            return
        }

        if (weightValue == null || weightValue <= 0) {
            errorMessage = "Berat badan tidak valid."
            return
        }

        if (targetValue == null || targetValue <= 0) {
            errorMessage = "Target berat badan tidak valid."
            return
        }

        if (ageValue == null || ageValue !in 13..100) {
            errorMessage = "Umur harus antara 13 sampai 100 tahun."
            return
        }

        if (sex !in listOf("male", "female")) {
            errorMessage = "Silakan pilih jenis kelamin."
            return
        }

        if (
            activityLevel !in listOf(
                "sedentary",
                "light",
                "moderate",
                "active"
            )
        ) {
            errorMessage = "Silakan pilih aktivitas harian."
            return
        }

        if (budgetValue == null || budgetValue <= 0) {
            errorMessage = "Monthly budget harus lebih dari 0."
            return
        }

        // CALCULATE DAILY CALORIE TARGET

        val calorieTarget = calculateDailyCalories(
            weight = weightValue,
            height = heightValue,
            age = ageValue,
            sex = sex,
            activityLevel = activityLevel
        )

        // PROFILE DATA

        val profile = SignUpProfile(
            fullName = fullName.trim(),
            height = heightValue,
            currentWeight = weightValue,
            targetWeight = targetValue,
            age = ageValue,
            sex = sex,
            activityLevel = activityLevel,
            dailyCalorieTarget = calorieTarget,
            monthlyBudget = budgetValue
        )

        isLoading = true

        viewModelScope.launch {

            try {

                when (
                    authRepository.signUp(
                        email = email.trim(),
                        password = password,
                        profile = profile
                    )
                ) {

                    SignUpResult.SignedIn -> {
                        password = ""
                        confirmPassword = ""
                        onSuccess()
                    }

                    SignUpResult.VerificationRequired -> {
                        password = ""
                        confirmPassword = ""

                        successMessage =
                            "Akun berhasil dibuat! " +
                                    "Silakan periksa email untuk verifikasi, " +
                                    "kemudian login kembali."
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                Log.e(
                    "NutriCentSignUp",
                    "Signup failed",
                    e
                )

                errorMessage = mapAuthError(e)

            } finally {

                isLoading = false
            }
        }
    }

    // ESTIMATED CALORIE CALCULATION
    // Mifflin-St Jeor BMR x activity multiplier.
    // Ini adalah estimasi kebutuhan kalori pemeliharaan,
    // bukan rekomendasi medis atau target defisit.

    private fun calculateDailyCalories(
        weight: Double,
        height: Double,
        age: Int,
        sex: String,
        activityLevel: String
    ): Int {

        val bmr = if (sex == "male") {
            (10 * weight) +
                    (6.25 * height) -
                    (5 * age) + 5
        } else {
            (10 * weight) +
                    (6.25 * height) -
                    (5 * age) - 161
        }

        val activityMultiplier = when (activityLevel) {
            "sedentary" -> 1.2
            "light" -> 1.375
            "moderate" -> 1.55
            "active" -> 1.725
            else -> 1.2
        }

        return (bmr * activityMultiplier).roundToInt()
    }

    private fun mapAuthError(exception: Exception): String {

        val message = generateSequence(exception as Throwable?) { it.cause }
            .take(5)
            .joinToString(" ") {
                "${it::class.simpleName}: ${it.message.orEmpty()}"
            }
            .lowercase()

        return when {

            "already registered" in message ||
                    "user already exists" in message ||
                    "email_exists" in message ||
                    "already been registered" in message ->

                "Akun sudah terdaftar. Silakan login."

            "password" in message &&
                    ("weak" in message || "short" in message) ->

                "Password terlalu lemah. Gunakan password yang lebih kuat."

            "invalid email" in message ||
                    "email address is invalid" in message ->

                "Format email tidak valid."

            "rate limit" in message ||
                    "too many requests" in message ->

                "Terlalu banyak percobaan. Coba lagi nanti."

            "unable to resolve host" in message ||
                    "failed to connect" in message ||
                    "timeout" in message ||
                    "network" in message ->

                "Koneksi internet bermasalah. Periksa koneksi kamu."

            "activity_level_check" in message ->

                "Data aktivitas harian tidak sesuai dengan database."

            "violates check constraint" in message ->

                "Data profil tidak sesuai dengan ketentuan database."

            "email not confirmed" in message ->

                "Email belum diverifikasi. Periksa inbox email."

            else ->

                "Pendaftaran gagal. Silakan coba lagi."
        }
    }
}
