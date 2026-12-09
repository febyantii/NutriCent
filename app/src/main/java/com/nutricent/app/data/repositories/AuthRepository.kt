package com.nutricent.app.data.repositories

import android.content.Context
import com.nutricent.app.data.model.SignUpProfile
import com.nutricent.app.data.remote.SupabaseClientProvider
import com.nutricent.app.data.remote.SupabaseUserService
import com.nutricent.app.data.remote.dto.ProfileRemoteDto
import com.nutricent.app.data.workers.SyncScheduler
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

sealed interface SignUpResult {
    data object SignedIn : SignUpResult
    data object VerificationRequired : SignUpResult
}

class AuthRepository {

    private val supabase = SupabaseClientProvider.client
    private val userService = SupabaseUserService()

    val sessionStatus: StateFlow<SessionStatus>
        get() = supabase.auth.sessionStatus

    suspend fun login(
        email: String,
        password: String
    ) {
        supabase.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }

        check(supabase.auth.currentSessionOrNull() != null) {
            "Login belum menghasilkan session."
        }
    }

    suspend fun loginWithGoogle() {
        supabase.auth.signInWith(Google)
    }

    suspend fun signUp(
        email: String,
        password: String,
        profile: SignUpProfile
    ): SignUpResult {
        supabase.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password

            data = buildJsonObject {
                put("full_name", JsonPrimitive(profile.fullName))
                put("height", JsonPrimitive(profile.height))
                put("current_weight", JsonPrimitive(profile.currentWeight))
                put("target_weight", JsonPrimitive(profile.targetWeight))
                put("age", JsonPrimitive(profile.age))
                put("sex", JsonPrimitive(profile.sex))
                put("activity_level", JsonPrimitive(profile.activityLevel))
                put(
                    "daily_calorie_target",
                    JsonPrimitive(profile.dailyCalorieTarget)
                )
                put(
                    "monthly_budget",
                    JsonPrimitive(profile.monthlyBudget)
                )
            }
        }

        return if (supabase.auth.currentSessionOrNull() != null) {
            SignUpResult.SignedIn
        } else {
            SignUpResult.VerificationRequired
        }
    }

    suspend fun logout(context: Context) {
        val userId = currentUserId()

        if (userId != null) {
            SyncScheduler.cancelSync(
                context = context.applicationContext,
                userId = userId
            )
        }

        supabase.auth.signOut()
    }

    /** True only when Supabase has restored an authenticated session locally. */
    fun hasActiveSession(): Boolean =
        supabase.auth.currentSessionOrNull() != null

    fun currentUserEmail(): String? {
        return supabase.auth.currentSessionOrNull()?.user?.email
    }

    suspend fun hasCompleteProfile(): Boolean {
        val userId = currentUserId() ?: return false
        val profile = userService.getProfile(userId) ?: return false

        return profile.fullName.isNotBlank() &&
                profile.height != null &&
                profile.currentWeight != null &&
                profile.targetWeight != null &&
                profile.age != null &&
                profile.sex != null &&
                profile.sex in listOf("male", "female") &&
                profile.activityLevel != null &&
                profile.activityLevel in listOf("sedentary", "light", "moderate", "active") &&
                profile.monthlyBudget != null
    }

    suspend fun completeGoogleProfile(profile: SignUpProfile) {
        val session = supabase.auth.currentSessionOrNull()
            ?: throw IllegalStateException("Sesi Google tidak ditemukan. Silakan login kembali.")

        val userId = session.user?.id
            ?: throw IllegalStateException("User ID Google tidak ditemukan.")

        userService.upsertProfile(
            ProfileRemoteDto(
                id = userId,
                fullName = profile.fullName,
                email = session.user?.email,
                height = profile.height,
                currentWeight = profile.currentWeight,
                targetWeight = profile.targetWeight,
                age = profile.age,
                sex = profile.sex,
                activityLevel = profile.activityLevel,
                dailyCalorieTarget = profile.dailyCalorieTarget,
                monthlyBudget = profile.monthlyBudget
            )
        )
    }

    fun currentUserId(): String? {
        return supabase.auth.currentSessionOrNull()
            ?.user?.id
    }
}