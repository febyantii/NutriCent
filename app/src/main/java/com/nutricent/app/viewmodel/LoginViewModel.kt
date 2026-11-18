
package com.nutricent.app.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.workers.SyncScheduler
import com.nutricent.app.util.Validators
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

enum class AuthMode {
    LOGIN
}

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    // INPUT STATE
    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var passwordVisible by mutableStateOf(false)
        private set

    // VALIDATION STATE
    var emailTouched by mutableStateOf(false)
        private set

    var passwordTouched by mutableStateOf(false)
        private set

    private var emailWasFocused = false
    private var passwordWasFocused = false

    // AUTH STATE
    var isLoading by mutableStateOf(false)
        private set

    var activeMode by mutableStateOf(AuthMode.LOGIN)
        private set

    var authError by mutableStateOf<String?>(null)
        private set

    var authMessage by mutableStateOf<String?>(null)
        private set

    // VALIDATION
    val emailError: String?
        get() = if (emailTouched) {
            Validators.validateEmail(email)
        } else null

    val passwordError: String?
        get() = if (passwordTouched) {
            Validators.validatePassword(password)
        } else null

    val isFormValid: Boolean
        get() =
            Validators.validateEmail(email) == null &&
                    Validators.validatePassword(password) == null

    // INPUT EVENTS
    fun onEmailChange(value: String) {
        email = value
        emailTouched = true
        authError = null
        authMessage = null
    }

    fun onPasswordChange(value: String) {
        password = value
        passwordTouched = true
        authError = null
        authMessage = null
    }

    fun onEmailFocusChange(focused: Boolean) {
        if (focused) {
            emailWasFocused = true
        } else if (emailWasFocused) {
            emailTouched = true
        }
    }

    fun onPasswordFocusChange(focused: Boolean) {
        if (focused) {
            passwordWasFocused = true
        } else if (passwordWasFocused) {
            passwordTouched = true
        }
    }

    fun togglePasswordVisible() {
        passwordVisible = !passwordVisible
    }

    // LOGIN
    fun submit(
        mode: AuthMode,
        context: Context,
        onSuccess: () -> Unit
    ) {
        if (isLoading) return

        emailTouched = true
        passwordTouched = true

        authError = null
        authMessage = null

        if (!isFormValid) return

        activeMode = mode
        isLoading = true

        viewModelScope.launch {
            try {
                val cleanEmail = email.trim()

                // LOGIN KE SUPABASE
                authRepository.login(
                    email = cleanEmail,
                    password = password
                )

                // AMBIL USER ID DARI SESSION SUPABASE
                val userId = authRepository.currentUserId()
                    ?: throw IllegalStateException(
                        "User ID tidak ditemukan setelah login."
                    )

                // JADWALKAN SINKRONISASI BERKALA
                SyncScheduler.schedulePeriodicSync(
                    context = context.applicationContext,
                    userId = userId
                )

                // JALANKAN SINKRONISASI PERTAMA
                SyncScheduler.scheduleOneTimeSync(
                    context = context.applicationContext,
                    userId = userId
                )

                // RESET VALIDATION STATE
                password = ""
                passwordTouched = false
                emailTouched = false

                passwordWasFocused = false
                emailWasFocused = false

                authError = null
                authMessage = null

                onSuccess()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                authError = mapAuthError(e)

            } finally {
                isLoading = false
            }
        }
    }

    private fun mapAuthError(exception: Exception): String {

        val message = generateSequence(exception as Throwable?) {
            it.cause
        }
            .take(5)
            .joinToString(" ") {
                "${it::class.simpleName}: ${it.message.orEmpty()}"
            }
            .lowercase()

        return when {
            "invalid login credentials" in message ||
                    "invalid_credentials" in message ||
                    "user not found" in message ||
                    "email not found" in message ->

                "Email belum terdaftar atau password tidak cocok. Periksa kembali email dan password kamu."

            "email not confirmed" in message ||
                    "email_not_confirmed" in message ->

                "Email belum diverifikasi. Silakan periksa inbox email kamu."

            "password" in message &&
                    ("weak" in message || "short" in message) ->

                "Password tidak memenuhi persyaratan keamanan."

            "rate limit" in message ||
                    "too many requests" in message ->

                "Terlalu banyak percobaan login. Silakan coba lagi nanti."

            "unable to resolve host" in message ||
                    "failed to connect" in message ||
                    "timeout" in message ||
                    "network" in message ->

                "Koneksi internet bermasalah. Periksa koneksi kamu."

            else ->
                "Login gagal. Silakan coba kembali."
        }
    }
}
