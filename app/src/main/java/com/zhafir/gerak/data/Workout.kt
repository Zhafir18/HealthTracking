package com.zhafir.gerak.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sport: String,
    /** Durasi total dalam detik. */
    val durationSec: Int,
    /** 0 = Ringan, 1 = Sedang, 2 = Berat */
    val intensity: Int,
    val calories: Int,
    val note: String,
    /** Waktu pencatatan dalam epoch milidetik. */
    val timestamp: Long,
    /** Jarak dalam kilometer (0 jika olahraga tidak punya jarak). */
    val distanceKm: Double = 0.0,
    /** Ringkasan isian spesifik olahraga, misalnya "5,0 km · 6:00 /km". */
    val detail: String = ""
)
