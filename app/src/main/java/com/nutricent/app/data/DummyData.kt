package com.nutricent.app.data

import com.nutricent.app.R
import com.nutricent.app.model.FoodLog
import com.nutricent.app.model.MealType
import java.time.LocalDate

/**
 * Data fallback sementara untuk hasil scan dengan ID khusus.
 *
 * Dataset jurnal, profil demo, dan akun demo tidak disimpan di sini
 * karena data utama aplikasi sekarang berasal dari Room/Supabase.
 */
object DummyData {

    const val SCANNED_FOOD_ID = 99

    private val scanFallbackDate: LocalDate = LocalDate.now()

    /**
     * Fallback navigasi untuk hasil scan yang belum tersimpan ke Room.
     * Hapus fallback ini setelah seluruh alur scanner selalu memakai data
     * hasil scan aktual dan tidak lagi membutuhkan ID khusus.
     */
    val scannedFood = FoodLog(
        id = SCANNED_FOOD_ID,
        name = "Hasil pemindaian makanan",
        mealType = MealType.LUNCH,
        calories = 0,
        carbs = 0,
        protein = 0,
        fat = 0,
        price = 0,
        notes = "",
        date = scanFallbackDate,
        imageRes = R.drawable.ic_launcher_foreground,
        isHomemade = false
    )
}
