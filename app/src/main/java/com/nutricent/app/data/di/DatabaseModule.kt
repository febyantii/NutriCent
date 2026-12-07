
package com.nutricent.app.data.di

import android.content.Context

import com.nutricent.app.data.local.AppDatabase

import com.nutricent.app.data.repositories.FoodRepository
import com.nutricent.app.data.repositories.UserRepository
import com.nutricent.app.data.repositories.WeightRepository
import com.nutricent.app.data.repositories.SyncRepository

import com.nutricent.app.data.remote.SupabaseClientProvider
import com.nutricent.app.data.remote.SupabaseFoodService
import com.nutricent.app.data.remote.SupabaseUserService
import com.nutricent.app.data.remote.SupabaseWeightService
import com.nutricent.app.data.remote.SupabaseStorageService

import io.github.jan.supabase.storage.storage

object DatabaseModule {

    @Volatile
    private var database: AppDatabase? = null

    private fun provideDatabase(context: Context): AppDatabase {
        return database ?: synchronized(this) {
            database ?: AppDatabase.getDatabase(
                context.applicationContext
            ).also {
                database = it
            }
        }
    }

    fun provideFoodRepository(context: Context): FoodRepository {
        val db = provideDatabase(context)
        return FoodRepository(db.foodLogDao())
    }

    fun provideUserRepository(context: Context): UserRepository {
        val db = provideDatabase(context)
        return UserRepository(db.userDao())
    }

    fun provideWeightRepository(context: Context): WeightRepository {
        val db = provideDatabase(context)
        return WeightRepository(db.weightLogDao())
    }

    fun provideSyncRepository(context: Context): SyncRepository {

        // Ambil Supabase Client
        val supabaseClient = SupabaseClientProvider.client

        // Buat Storage Service
        val storageService = SupabaseStorageService(
            storage = supabaseClient.storage
        )

        return SyncRepository(
            foodRepository = provideFoodRepository(context),
            userRepository = provideUserRepository(context),
            weightRepository = provideWeightRepository(context),

            foodService = SupabaseFoodService(),
            userService = SupabaseUserService(),
            weightService = SupabaseWeightService(),

            storageService = storageService
        )
    }
}
