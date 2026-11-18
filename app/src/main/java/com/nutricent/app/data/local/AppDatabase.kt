package com.nutricent.app.data.local

import android.content.Context

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import com.nutricent.app.data.local.dao.FoodLogDao
import com.nutricent.app.data.local.dao.UserDao
import com.nutricent.app.data.local.dao.WeightLogDao

import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.data.local.entities.WeightLogEntity

@Database(
    entities = [
        FoodLogEntity::class,
        UserEntity::class,
        WeightLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodLogDao(): FoodLogDao

    abstract fun userDao(): UserDao

    abstract fun weightLogDao(): WeightLogDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nutricent_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}