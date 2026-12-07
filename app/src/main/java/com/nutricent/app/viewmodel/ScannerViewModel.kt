
package com.nutricent.app.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.nutricent.app.data.local.AppDatabase
import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.data.remote.GeminiFoodService
import com.nutricent.app.data.repositories.AuthRepository
import com.nutricent.app.data.repositories.FoodRepository
import com.nutricent.app.data.workers.SyncScheduler

import com.nutricent.app.model.MealType
import com.nutricent.app.model.NutritionResult
import com.nutricent.app.util.ImageHelper

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

data class ScannerUiState(
    val capturedImagePath: String? = null,
    val isAnalyzing: Boolean = false,
    val analysisError: String? = null,
    val nutritionResult: NutritionResult? = null,
    val isAnalysisCompleted: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val saveError: String? = null
)

class ScannerViewModel(
    private val geminiFoodService: GeminiFoodService = GeminiFoodService(),
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    // =====================================
    // CAMERA
    // =====================================

    fun onPhotoCaptured(
        context: Context,
        bitmap: Bitmap
    ) {
        viewModelScope.launch {

            val savedPath = withContext(Dispatchers.IO) {
                ImageHelper.saveBitmapToInternalStorage(
                    context,
                    bitmap
                )
            }

            if (savedPath != null) {
                _uiState.update {
                    it.copy(
                        capturedImagePath = savedPath,
                        analysisError = null,
                        nutritionResult = null,
                        isAnalysisCompleted = false,
                        saveSuccess = false,
                        saveError = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        analysisError = "Gagal menyimpan foto sementara."
                    )
                }
            }
        }
    }

    // =====================================
    // GALLERY
    // =====================================

    fun onGalleryImageSelected(
        context: Context,
        uri: Uri?
    ) {
        if (uri == null) return

        viewModelScope.launch {

            val savedPath = withContext(Dispatchers.IO) {
                ImageHelper.saveUriToInternalStorage(
                    context,
                    uri
                )
            }

            if (savedPath != null) {
                _uiState.update {
                    it.copy(
                        capturedImagePath = savedPath,
                        analysisError = null,
                        nutritionResult = null,
                        isAnalysisCompleted = false,
                        saveSuccess = false,
                        saveError = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        analysisError = "Gagal memuat foto dari galeri."
                    )
                }
            }
        }
    }

    // =====================================
    // RETAKE PHOTO
    // =====================================

    fun retakePhoto() {
        _uiState.update {
            it.copy(
                capturedImagePath = null,
                isAnalyzing = false,
                analysisError = null,
                nutritionResult = null,
                isAnalysisCompleted = false,
                saveSuccess = false,
                saveError = null
            )
        }
    }

    fun clearAnalysisError() {
        _uiState.update {
            it.copy(analysisError = null)
        }
    }

    // =====================================
    // ANALYZE FOOD
    // =====================================

    fun analyzeCurrentPhoto() {

        val imagePath = _uiState.value.capturedImagePath
            ?: return

        if (_uiState.value.isAnalyzing) return

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isAnalyzing = true,
                    analysisError = null,
                    isAnalysisCompleted = false
                )
            }

            val base64 = withContext(Dispatchers.IO) {
                ImageHelper.compressImageToBase64(imagePath)
            }

            if (base64 == null) {
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        analysisError =
                            "Gagal memproses gambar sebelum dikirim ke AI."
                    )
                }
                return@launch
            }

            val result = withContext(Dispatchers.IO) {
                geminiFoodService.analyzeFoodImage(base64)
            }

            result.fold(

                onSuccess = { nutrition ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            nutritionResult = nutrition,
                            isAnalysisCompleted = true,
                            analysisError = null
                        )
                    }
                },

                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isAnalyzing = false,
                            analysisError = error.message
                                ?: "Terjadi kesalahan saat menganalisis foto."
                        )
                    }
                }
            )
        }
    }

    fun consumeNavigationEvent() {
        _uiState.update {
            it.copy(isAnalysisCompleted = false)
        }
    }

    // =====================================
    // SAVE SCANNED FOOD
    // =====================================

    fun saveScannedFood(
        context: Context,
        foodName: String,
        calories: Int,
        carbs: Int,
        protein: Int,
        fat: Int,
        mealType: MealType,
        price: Int,
        date: LocalDate,
        notes: String,
        isHomemade: Boolean
    ) {

        if (_uiState.value.isSaving ||
            _uiState.value.saveSuccess
        ) {
            return
        }

        val userId = authRepository.currentUserId()

        if (userId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    saveError =
                        "Sesi pengguna tidak ditemukan. Silakan login ulang."
                )
            }
            return
        }

        if (foodName.isBlank()) {
            _uiState.update {
                it.copy(
                    saveError = "Nama makanan tidak boleh kosong."
                )
            }
            return
        }

        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isSaving = true,
                    saveError = null
                )
            }

            try {

                val imagePath = _uiState.value.capturedImagePath

                // Foto wajib tersedia untuk hasil scan yang memakai foto.
                if (imagePath.isNullOrBlank()) {
                    throw IllegalStateException(
                        "Foto makanan belum tersedia. Ambil foto atau pilih dari galeri."
                    )
                }

                val database = AppDatabase.getDatabase(
                    context.applicationContext
                )

                val foodRepository = FoodRepository(
                    database.foodLogDao()
                )

                val epochMillis = date
                    .atStartOfDay(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli()

                val entity = FoodLogEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    foodName = foodName.trim(),
                    mealType = mealType.name,
                    calories = calories.coerceAtLeast(0),
                    carbs = carbs.coerceAtLeast(0).toDouble(),
                    protein = protein.coerceAtLeast(0).toDouble(),
                    fat = fat.coerceAtLeast(0).toDouble(),
                    price = price.coerceAtLeast(0),
                    notes = notes.trim(),

                    // Simpan path foto lokal terlebih dahulu.
                    imageUrl = imagePath,

                    isHomemade = isHomemade,
                    consumedAt = epochMillis,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis(),
                    syncStatus = "PENDING",
                    isDeleted = false
                )

                // Simpan ke Room.
                withContext(Dispatchers.IO) {
                    foodRepository.addFood(entity)
                }

                // Jadwalkan upload ke Supabase melalui WorkManager.
                SyncScheduler.scheduleOneTimeSync(
                    context = context.applicationContext,
                    userId = userId
                )

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveSuccess = true,
                        saveError = null
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveSuccess = false,
                        saveError =
                            "Gagal menyimpan data makanan: ${e.message}"
                    )
                }
            }
        }
    }

    // =====================================
    // RESET
    // =====================================

    fun resetState() {
        _uiState.value = ScannerUiState()
    }
}
