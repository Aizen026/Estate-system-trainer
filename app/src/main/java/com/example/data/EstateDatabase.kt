package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        QuestEntity::class,
        HostProfileEntity::class,
        CustomMemeEntity::class,
        RoastLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class EstateDatabase : RoomDatabase() {
    abstract fun estateDao(): EstateDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE host_profile ADD COLUMN hostNickname TEXT NOT NULL DEFAULT 'Host'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE quests ADD COLUMN isPenalty INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE quests ADD COLUMN isDaily INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE quests ADD COLUMN lastResetDayEpoch INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE quests ADD COLUMN isBoss INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE quests ADD COLUMN subtasksJson TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE host_profile ADD COLUMN streakDays INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN lastClearDayEpoch INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN rpDebt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN javierMode INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN soundEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN builtUpgradesCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN weeklyClears INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN weeklySnoozes INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN weeklyAbandons INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE host_profile ADD COLUMN weekStartEpoch INTEGER NOT NULL DEFAULT 0")
            }
        }

        @Volatile
        private var INSTANCE: EstateDatabase? = null

        fun getInstance(context: Context): EstateDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EstateDatabase::class.java,
                    "estate_system.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
