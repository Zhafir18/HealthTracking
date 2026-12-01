package com.zhafir.gerak.domain

import java.util.Locale
import kotlin.math.roundToInt

enum class SportType { Run, Cycle, Swim, Gym, Futsal, Yoga, Other }

data class Sport(val name: String, val type: SportType)

/** Isian sebuah sesi. Field yang tidak relevan untuk suatu olahraga diabaikan. */
data class WorkoutForm(
    val sport: String,
    /** Durasi total dalam detik (pengguna mengisi menit dan detik). */
    val durationSec: Int,
    /** Kilometer untuk lari dan sepeda, meter untuk renang. */
    val distance: Double = 0.0,
    /** Pilihan spesifik olahraga: gaya renang, fokus gym, jenis sesi futsal, atau gaya yoga. */
    val option: Int = 0,
    val sets: Int = 0,
    val goals: Int = 0,
    val intensity: Int = 1
)

object Sports {
    val all = listOf(
        Sport("Lari", SportType.Run),
        Sport("Sepeda", SportType.Cycle),
        Sport("Renang", SportType.Swim),
        Sport("Gym", SportType.Gym),
        Sport("Futsal", SportType.Futsal),
        Sport("Yoga", SportType.Yoga),
        Sport("Lainnya", SportType.Other)
    )

    val intensities = listOf("Ringan", "Sedang", "Berat")
    val swimStyles = listOf("Bebas", "Dada", "Punggung", "Kupu-kupu")
    val gymFocus = listOf("Dada", "Punggung", "Kaki", "Bahu", "Lengan", "Full body")
    val futsalModes = listOf("Latihan", "Pertandingan")
    val yogaStyles = listOf("Hatha", "Vinyasa", "Yin")

    private val swimMet = listOf(7.0, 10.3, 4.8, 13.8)
    private val gymMet = listOf(3.5, 5.0, 6.0)
    private val futsalMet = listOf(7.0, 10.0)
    private val yogaMet = listOf(2.5, 4.0, 2.0)
    private val otherMet = listOf(3.0, 5.0, 7.0)

    private val idLocale: Locale = Locale.forLanguageTag("id-ID")

    fun typeOf(name: String): SportType = all.firstOrNull { it.name == name }?.type ?: SportType.Other

    fun defaultDistance(type: SportType): Double = when (type) {
        SportType.Run -> 5.0
        SportType.Cycle -> 15.0
        SportType.Swim -> 500.0
        else -> 0.0
    }

    private fun <T> pick(list: List<T>, index: Int): T = list[index.coerceIn(0, list.lastIndex)]

    fun speedKmh(form: WorkoutForm): Double =
        if (form.durationSec > 0) form.distance / (form.durationSec / 3600.0) else 0.0

    private fun cyclingMet(speedKmh: Double): Double = when {
        speedKmh < 16 -> 4.0
        speedKmh < 19 -> 6.0
        speedKmh < 22 -> 8.0
        speedKmh < 25 -> 10.0
        else -> 12.0
    }

    /**
     * Perkiraan kalori terbakar (kkal), memakai berat badan:
     * - Lari: sekitar 1,036 kkal x berat (kg) x jarak (km).
     * - Lainnya: MET x berat (kg) x durasi (jam), dengan MET sesuai olahraga dan pilihannya.
     */
    fun estimate(form: WorkoutForm, weightKg: Int): Int {
        val type = typeOf(form.sport)
        if (type == SportType.Run) return (1.036 * weightKg * form.distance).roundToInt()
        val met = when (type) {
            SportType.Cycle -> cyclingMet(speedKmh(form))
            SportType.Swim -> pick(swimMet, form.option)
            SportType.Gym -> pick(gymMet, form.intensity)
            SportType.Futsal -> pick(futsalMet, form.option)
            SportType.Yoga -> pick(yogaMet, form.option)
            else -> pick(otherMet, form.intensity)
        }
        return (met * weightKg * form.durationSec / 3600.0).roundToInt()
    }

    fun distanceKm(form: WorkoutForm): Double = when (typeOf(form.sport)) {
        SportType.Run, SportType.Cycle -> form.distance
        SportType.Swim -> form.distance / 1000.0
        else -> 0.0
    }

    private fun decimal(value: Double): String = String.format(idLocale, "%.1f", value)

    private fun clock(totalSeconds: Int): String = "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)

    /** Teks durasi untuk ditampilkan, misalnya "45 menit", "32 menit 15 detik", atau "50 detik". */
    fun durationText(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return when {
            seconds == 0 -> "$minutes menit"
            minutes == 0 -> "$seconds detik"
            else -> "$minutes menit $seconds detik"
        }
    }

    /** Info hasil hitung yang tampil langsung saat mengisi (pace atau kecepatan), jika relevan. */
    fun liveInfo(form: WorkoutForm): String? {
        if (form.durationSec <= 0 || form.distance <= 0.0) return null
        return when (typeOf(form.sport)) {
            SportType.Run -> "Pace ${clock((form.durationSec / form.distance).roundToInt())} /km"
            SportType.Cycle -> "Kecepatan rata-rata ${decimal(speedKmh(form))} km/jam"
            SportType.Swim -> "Pace ${clock((form.durationSec / (form.distance / 100)).roundToInt())} /100 m"
            else -> null
        }
    }

    /** Ringkasan singkat yang disimpan dan ditampilkan di riwayat. */
    fun detail(form: WorkoutForm): String = when (typeOf(form.sport)) {
        SportType.Run -> "${decimal(form.distance)} km · ${liveInfo(form)?.removePrefix("Pace ") ?: "-"}"
        SportType.Cycle -> "${decimal(form.distance)} km · ${decimal(speedKmh(form))} km/jam"
        SportType.Swim -> "${pick(swimStyles, form.option)} · ${form.distance.roundToInt()} m"
        SportType.Gym -> "${pick(gymFocus, form.option)} · ${form.sets} set · ${pick(intensities, form.intensity)}"
        SportType.Futsal -> "${pick(futsalModes, form.option)} · ${form.goals} gol"
        SportType.Yoga -> pick(yogaStyles, form.option)
        SportType.Other -> pick(intensities, form.intensity)
    }
}
