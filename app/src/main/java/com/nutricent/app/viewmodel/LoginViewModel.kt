package com.nutricent.app.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.workers.SyncScheduler
import com.nutricent.app.util.Validators
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class AuthMode {
    LOGIN,
    GOOGLE
}

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private var googleSessionJob: Job? = null

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var passwordVisible by mutableStateOf(false)
        private set

    var emailTouched by mutableStateOf(false)
        private set

    var passwordTouched by mutableStateOf(false)
        private set

    private var emailWasFocused = false
    private var passwordWasFocused = false

    var isLoading by mutableStateOf(false)
        private set

    var activeMode by mutableStateOf(AuthMode.LOGIN)
        private set

    var authError by mutableStateOf<String?>(null)
        private set

    var authMessage by mutableStateOf<String?>(null)
        private set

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

                authRepository.login(
                    email = cleanEmail,
                    password = password
                )

                val userId = authRepository.currentUserId()
                    ?: throw IllegalStateException(
                        "User ID tidak ditemukan setelah login."
                    )

                scheduleUserSync(context, userId)
                resetFormState()
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val existingUserId = authRepository.currentUserId()
                val existingEmail = authRepository.currentUserEmail()

                // Offline continuation is allowed only when Supabase already restored
                // an authenticated session for the same email. This does NOT authenticate
                // a new account or verify a password while offline.
                val hasMatchingStoredSession =
                    existingUserId != null &&
                            existingEmail.equals(email.trim(), ignoreCase = true)

                if (hasMatchingStoredSession && isNetworkError(e)) {
                    android.util.Log.i(
                        "NutriCentAuth",
                        "Continuing offline with restored session userId=$existingUserId"
                    )
                    scheduleUserSync(context, existingUserId!!)
                    resetFormState()
                    onSuccess()
                } else {
                    authError = mapAuthError(e)
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun signInWithGoogle(
        context: Context,
        onSuccess: (email: String, profileComplete: Boolean) -> Unit
    ) {
        if (isLoading) return

        activeMode = AuthMode.GOOGLE
        isLoading = true
        authError = null
        authMessage = null

        // Keep OAuth, session waiting, profile lookup, and navigation in one job.
        // A separate observer can immediately consume an old Authenticated StateFlow
        // value before the newly launched OAuth flow has completed.
        googleSessionJob?.cancel()
        googleSessionJob = viewModelScope.launch {
            try {
                android.util.Log.d("NutriCentAuth", "Google sign-in started")

                // If Supabase already has a valid session, resolve that account.
                // Otherwise start OAuth and wait for the callback to establish it.
                if (authRepository.currentUserId() == null) {
                    authRepository.loginWithGoogle()
                    authRepository.sessionStatus.first { status ->
                        status is SessionStatus.Authenticated
                    }
                }

                val userId = authRepository.currentUserId()
                    ?: throw IllegalStateException(
                        "OAuth selesai tetapi session Supabase tidak ditemukan."
                    )

                val email = authRepository.currentUserEmail().orEmpty()
                android.util.Log.d(
                    "NutriCentAuth",
                    "Supabase session ready; checking profile for userId=$userId"
                )

                val profileComplete = try {
                    authRepository.hasCompleteProfile()
                } catch (remoteError: Exception) {
                    // A restored Supabase session can still be used offline.
                    // Resolve the profile from Room instead of blocking navigation
                    // on a remote PostgREST request.
                    android.util.Log.w(
                        "NutriCentAuth",
                        "Remote profile check unavailable; falling back to Room",
                        remoteError
                    )

                    val localProfile = DatabaseModule
                        .provideUserRepository(context.applicationContext)
                        .getUserOnce(userId)

                    localProfile != null &&
                            localProfile.fullName.isNotBlank() &&
                            localProfile.height > 0.0 &&
                            localProfile.currentWeight > 0.0 &&
                            localProfile.targetWeight > 0.0 &&
                            localProfile.age > 0 &&
                            localProfile.sex in listOf("male", "female") &&
                            localProfile.activityLevel in
                            listOf("sedentary", "light", "moderate", "active") &&
                            localProfile.monthlyBudget > 0L
                }

                android.util.Log.d(
                    "NutriCentAuth",
                    "Profile check completed: profileComplete=$profileComplete"
                )

                if (profileComplete) {
                    scheduleUserSync(context, userId)
                }

                resetFormState()
                onSuccess(email, profileComplete)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e(
                    "NutriCentAuth",
                    "Google authentication/profile check failed",
                    e
                )
                authError = mapAuthError(e)
            } finally {
                isLoading = false
            }
        }
    }

    private fun scheduleUserSync(context: Context, userId: String) {
        SyncScheduler.schedulePeriodicSync(
            context = context.applicationContext,
            userId = userId
        )

        SyncScheduler.scheduleOneTimeSync(
            context = context.applicationContext,
            userId = userId
        )
    }

    private fun resetFormState() {
        password = ""
        passwordTouched = false
        emailTouched = false
        passwordWasFocused = false
        emailWasFocused = false
        authError = null
        authMessage = null
    }

    private fun isNetworkError(exception: Exception): Boolean {
        val message = generateSequence(exception as Throwable?) { it.cause }
            .take(6)
            .joinToString(" ") { "${it::class.simpleName}: ${it.message.orEmpty()}" }
            .lowercase()

        return listOf(
            "unable to resolve host",
            "failed to connect",
            "timeout",
            "network",
            "no address associated with hostname",
            "connection reset",
            "socketexception"
        ).any { it in message }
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