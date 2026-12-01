package com.zhafir.gerak.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhafir.gerak.data.Workout
import com.zhafir.gerak.domain.bestStreak
import com.zhafir.gerak.domain.toLocalDate
import com.zhafir.gerak.domain.weekStart
import com.zhafir.gerak.ui.components.Panel
import com.zhafir.gerak.ui.components.ScreenTitle
import com.zhafir.gerak.ui.components.StatTile
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.AccentDim
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.PanelHigh
import com.zhafir.gerak.ui.theme.TextMain
import java.time.LocalDate
import java.util.Locale

private val dayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

@Composable
fun StatsScreen(workouts: List<Workout>) {
    val today = LocalDate.now()
    val start = weekStart(today)
    val minutesPerDay = List(7) { offset ->
        val day = start.plusDays(offset.toLong())
        workouts.filter { it.timestamp.toLocalDate() == day }.sumOf { it.durationSec } / 60
    }
    val weekWorkouts = workouts.filter { !it.timestamp.toLocalDate().isBefore(start) }
    val maxMinutes = (minutesPerDay.maxOrNull() ?: 0).coerceAtLeast(1)
    val favorite = workouts.groupingBy { it.sport }.eachCount().maxByOrNull { it.value }?.key ?: "-"
    val average = if (workouts.isEmpty()) 0 else workouts.sumOf { it.durationSec } / 60 / workouts.size
    val best = bestStreak(workouts.map { it.timestamp.toLocalDate() }.toSet())

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenTitle("Statistik")

        Panel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("Durasi latihan minggu ini", color = Muted, fontSize = 13.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        (weekWorkouts.sumOf { it.durationSec } / 60).toString(),
                        color = TextMain,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(" menit", color = Muted, fontSize = 14.sp, modifier = Modifier.padding(bottom = 5.dp))
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    minutesPerDay.forEachIndexed { index, minutes ->
                        val isToday = start.plusDays(index.toLong()) == today
                        Column(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.Bottom,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val barHeight = if (minutes == 0) 6.dp else (minutes.toFloat() / maxMinutes * 110f).coerceAtLeast(6f).dp
                            Box(
                                Modifier
                                    .width(22.dp)
                                    .height(barHeight)
                                    .background(
                                        color = when {
                                            minutes == 0 -> PanelHigh
                                            isToday -> Accent
                                            else -> AccentDim
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(dayNames[index], color = Muted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Kalori minggu ini", weekWorkouts.sumOf { it.calories }.toString(), "kkal", Modifier.weight(1f))
            StatTile("Streak terbaik", best.toString(), "hari", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Olahraga favorit", favorite, modifier = Modifier.weight(1f))
            StatTile("Rata-rata sesi", average.toString(), "mnt", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(
                "Jarak minggu ini",
                String.format(Locale.forLanguageTag("id-ID"), "%.1f", weekWorkouts.sumOf { it.distanceKm }),
                "km",
                Modifier.weight(1f)
            )
            StatTile("Sesi minggu ini", weekWorkouts.size.toString(), "sesi", Modifier.weight(1f))
        }
    }
}
