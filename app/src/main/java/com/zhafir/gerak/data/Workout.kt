package com.zhafir.gerak.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sport: String,
    val durationMin: Int,
    /** 0 = Ringan, 1 = Sedang, 2 = Berat */
    val intensity: Int,
    val calories: Int,
    val note: String,
    /** Waktu pencatatan dalam epoch milidetik. */
    val timestamp: Long
)
