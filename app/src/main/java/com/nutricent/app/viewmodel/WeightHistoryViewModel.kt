package com.nutricent.app.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nutricent.app.data.di.DatabaseModule
import com.nutricent.app.data.local.entities.WeightLogEntity
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.repositories.WeightRepository
import com.nutricent.app.data.workers.SyncScheduler
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/**
 * Mengelola riwayat berat badan untuk pengguna yang sedang login.
 * Seluruh operasi data melalui WeightRepository (Room local-first).
 */
class WeightHistoryViewModel(application: Application) : AndroidViewModel(application) {

    private val weightRepository: WeightRepository =
        DatabaseModule.provideWeightRepository(application)
    private val authRepository = AuthRepository()

    private var activeUserId: String? = null
    private var weightCollectionJob: Job? = null

    var weightLogs by mutableStateOf<List<WeightLogEntity>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    fun onUserAuthenticated() {
        val userId = authRepository.currentUserId()
        if (userId.isNullOrBlank()) {
            weightLogs = emptyList()
            errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
            return
        }

        if (activeUserId == userId && weightCollectionJob?.isActive == true) return

        activeUserId = userId
        weightCollectionJob?.cancel()
        weightLogs = emptyList()
        isLoading = true
        errorMessage = null

        weightCollectionJob = viewModelScope.launch {
            try {
                weightRepository.getWeightLogs(userId).collect { logs ->
                    weightLogs = logs.sortedByDescending { it.recordedAt }
                    isLoading = false
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                isLoading = false
                errorMessage = exception.message ?: "Gagal memuat riwayat berat badan."
            }
        }
    }

    fun addWeightLog(
        weight: Double,
        notes: String = "",
        recordedAt: Long = System.currentTimeMillis()
    ) {
        val userId = activeUserId ?: authRepository.currentUserId()
        if (userId.isNullOrBlank()) {
            errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
            return
        }

        validateWeight(weight)?.let {
            errorMessage = it
            successMessage = null
            return
        }

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            successMessage = null
            try {
                val now = System.currentTimeMillis()
                val newLog = WeightLogEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    weight = weight,
                    recordedAt = recordedAt,
                    notes = notes.trim(),
                    updatedAt = now,
                    isDeleted = false,
                    syncStatus = "PENDING"
                )
                weightRepository.addWeightLog(newLog)
                scheduleSync(userId)
                successMessage = "Catatan berat badan berhasil ditambahkan."
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Gagal menambahkan catatan berat badan."
            } finally {
                isSaving = false
            }
        }
    }

    fun updateWeightLog(
        id: String,
        weight: Double,
        notes: String,
        recordedAt: Long
    ) {
        val userId = activeUserId ?: authRepository.currentUserId()
        if (userId.isNullOrBlank()) {
            errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
            return
        }

        validateWeight(weight)?.let {
            errorMessage = it
            successMessage = null
            return
        }

        val existing = weightLogs.firstOrNull { it.id == id && it.userId == userId }
        if (existing == null) {
            errorMessage = "Catatan berat badan tidak ditemukan. Muat ulang halaman dan coba lagi."
            return
        }

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            successMessage = null
            try {
                weightRepository.updateWeightLog(
                    existing.copy(
                        weight = weight,
                        notes = notes.trim(),
                        recordedAt = recordedAt,
                        updatedAt = System.currentTimeMillis(),
                        isDeleted = false
                    )
                )
                scheduleSync(userId)
                successMessage = "Catatan berat badan berhasil diperbarui."
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Gagal memperbarui catatan berat badan."
            } finally {
                isSaving = false
            }
        }
    }

    fun deleteWeightLog(id: String) {
        val userId = activeUserId ?: authRepository.currentUserId()
        if (userId.isNullOrBlank()) {
            errorMessage = "Sesi pengguna tidak ditemukan. Silakan login kembali."
            return
        }
        if (weightLogs.none { it.id == id && it.userId == userId }) {
            errorMessage = "Catatan berat badan tidak ditemukan."
            return
        }

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            successMessage = null
            try {
                weightRepository.deleteWeightLog(id = id, userId = userId)
                scheduleSync(userId)
                successMessage = "Catatan berat badan berhasil dihapus."
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                errorMessage = exception.message ?: "Gagal menghapus catatan berat badan."
            } finally {
                isSaving = false
            }
        }
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    private fun validateWeight(weight: Double): String? {
        if (!weight.isFinite()) return "Berat badan harus berupa angka yang valid."
        if (weight !in 20.0..400.0) return "Berat badan harus antara 20 dan 400 kg."
        return null
    }

    private fun scheduleSync(userId: String) {
        SyncScheduler.scheduleOneTimeSync(
            context = getApplication<Application>(),
            userId = userId
        )
    }

    override fun onCleared() {
        weightCollectionJob?.cancel()
        super.onCleared()
    }
}
