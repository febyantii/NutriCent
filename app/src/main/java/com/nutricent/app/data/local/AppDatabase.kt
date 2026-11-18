
package com.nutricent.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodLogDao(): FoodLogDao

    abstract fun userDao(): UserDao

    abstract fun weightLogDao(): WeightLogDao

    companion object {

        private const val DATABASE_NAME =
            "nutricent_database"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // MIGRATION VERSION 1 TO 2
        private val MIGRATION_1_2 =
            object : Migration(1, 2) {

                override fun migrate(
                    database: SupportSQLiteDatabase
                ) {
                    database.execSQL(
                        """
                        ALTER TABLE food_logs
                        ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0
                        """.trimIndent()
                    )
                }
            }

        // DATABASE INSTANCE
        fun getDatabase(
            context: Context
        ): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}
