package com.zigis.paleontologas.features.library.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Period::class], version = 3, exportSchema = false)
@TypeConverters(DoubleListConverter::class)
abstract class PeriodDatabase : RoomDatabase() {

    abstract fun periodDao(): PeriodDao

    companion object {

        @Volatile
        private var INSTANCE: PeriodDatabase? = null

        fun getInstance(context: Context): PeriodDatabase = INSTANCE
            ?: synchronized(this) {
                INSTANCE ?: createDatabase(context).also { INSTANCE = it }
            }

        private fun createDatabase(context: Context): PeriodDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                PeriodDatabase::class.java,
                "periods"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .fallbackToDestructiveMigration(true)
                .build()
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE periods ADD COLUMN mapAuthor TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf("early", "mid", "late").forEach { prefix ->
                    db.execSQL("ALTER TABLE periods ADD COLUMN ${prefix}_startInMillionYears REAL NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE periods ADD COLUMN ${prefix}_endInMillionYears REAL NOT NULL DEFAULT 0")
                    db.execSQL("ALTER TABLE periods ADD COLUMN ${prefix}_tropicalSeaSurfaceTemperature TEXT NOT NULL DEFAULT ''")
                    db.execSQL("ALTER TABLE periods ADD COLUMN ${prefix}_globalMeanTemperature TEXT NOT NULL DEFAULT ''")
                    db.execSQL("ALTER TABLE periods ADD COLUMN ${prefix}_atmosphericOxygen TEXT NOT NULL DEFAULT ''")
                }
            }
        }
    }
}
