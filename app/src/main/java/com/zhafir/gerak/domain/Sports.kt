package com.zhafir.gerak.domain

import kotlin.math.roundToInt

data class Sport(val name: String, val kcalPerMinute: Int)

object Sports {
    val all = listOf(
        Sport("Lari", 10),
        Sport("Gym", 7),
        Sport("Renang", 9),
        Sport("Futsal", 9),
        Sport("Yoga", 4),
        Sport("Sepeda", 8),
        Sport("Lainnya", 6)
    )

    val intensities = listOf("Ringan", "Sedang", "Berat")
    private val multipliers = listOf(0.8, 1.0, 1.2)

    /** Perkiraan kasar kalori terbakar (kkal) untuk sebuah sesi. */
    fun estimate(sport: String, durationMin: Int, intensity: Int): Int {
        val perMinute = all.firstOrNull { it.name == sport }?.kcalPerMinute ?: 6
        return (perMinute * durationMin * multipliers[intensity.coerceIn(0, 2)]).roundToInt()
    }
}
