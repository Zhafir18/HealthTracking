package com.zhafir.gerak.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [Workout::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /** Versi 2 menambah jarak dan ringkasan detail per olahraga. Data lama tetap aman. */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN distanceKm REAL NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE workouts ADD COLUMN detail TEXT NOT NULL DEFAULT ''")
            }
        }

        /** Versi 3 mengganti durasi menit menjadi detik (menit lama dikali 60). */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE workouts_new (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "sport TEXT NOT NULL, " +
                        "durationSec INTEGER NOT NULL, " +
                        "intensity INTEGER NOT NULL, " +
                        "calories INTEGER NOT NULL, " +
                        "note TEXT NOT NULL, " +
                        "timestamp INTEGER NOT NULL, " +
                        "distanceKm REAL NOT NULL, " +
                        "detail TEXT NOT NULL)"
                )
                db.execSQL(
                    "INSERT INTO workouts_new (id, sport, durationSec, intensity, calories, note, timestamp, distanceKm, detail) " +
                        "SELECT id, sport, durationMin * 60, intensity, calories, note, timestamp, distanceKm, detail FROM workouts"
                )
                db.execSQL("DROP TABLE workouts")
                db.execSQL("ALTER TABLE workouts_new RENAME TO workouts")
            }
        }

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gerak.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
