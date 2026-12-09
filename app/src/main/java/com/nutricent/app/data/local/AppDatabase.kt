
package com.nutricent.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.nutricent.app.data.local.dao.FoodLogDao
import com.nutricent.app.data.local.dao.NotificationDao
import com.nutricent.app.data.local.dao.UserDao
import com.nutricent.app.data.local.dao.WeightLogDao
import com.nutricent.app.data.local.entities.FoodLogEntity
import com.nutricent.app.data.local.entities.NotificationEntity
import com.nutricent.app.data.local.entities.UserEntity
import com.nutricent.app.data.local.entities.WeightLogEntity

@Database(
    entities = [
        FoodLogEntity::class,
        UserEntity::class,
        WeightLogEntity::class,
        NotificationEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun foodLogDao(): FoodLogDao

    abstract fun userDao(): UserDao

    abstract fun weightLogDao(): WeightLogDao

    abstract fun notificationDao(): NotificationDao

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

        private val MIGRATION_2_3 =
            object : Migration(2, 3) {
                override fun migrate(database: SupportSQLiteDatabase) {
                    database.execSQL(
                        """
                        CREATE TABLE IF NOT EXISTS notifications (
                            id TEXT NOT NULL PRIMARY KEY,
                            userId TEXT NOT NULL,
                            title TEXT NOT NULL,
                            message TEXT NOT NULL,
                            type TEXT NOT NULL,
                            createdAt INTEGER NOT NULL,
                            isRead INTEGER NOT NULL
                        )
                        """.trimIndent()
                    )
                    database.execSQL(
                        "CREATE INDEX IF NOT EXISTS index_notifications_userId_createdAt ON notifications(userId, createdAt)"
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
        }
    }
}
