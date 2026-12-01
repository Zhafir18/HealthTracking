package com.zhafir.gerak.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhafir.gerak.data.Workout
import com.zhafir.gerak.domain.currentStreak
import com.zhafir.gerak.domain.toLocalDate
import com.zhafir.gerak.domain.weekStart
import com.zhafir.gerak.ui.components.Panel
import com.zhafir.gerak.ui.components.ProgressRing
import com.zhafir.gerak.ui.components.StatTile
import com.zhafir.gerak.ui.components.WorkoutRow
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.OnAccent
import com.zhafir.gerak.ui.theme.TextMain
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(workouts: List<Workout>, goal: Int, onLog: () -> Unit) {
    val today = LocalDate.now()
    val weekStart = weekStart(today)
    val dates = workouts.map { it.timestamp.toLocalDate() }
    val weekCount = dates.count { !it.isBefore(weekStart) }
    val todayWorkouts = workouts.filter { it.timestamp.toLocalDate() == today }
    val streak = currentStreak(dates.toSet(), today)
    val remaining = goal - weekCount
    val dateText = today.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("id-ID")))

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column {
            Text(dateText, color = Muted, fontSize = 14.sp)
            Text("Halo!", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }

        Panel(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                ProgressRing(
                    progress = if (goal > 0) weekCount.toFloat() / goal else 0f,
                    title = "$weekCount/$goal",
                    subtitle = "sesi"
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Target minggu ini", color = Muted, fontSize = 13.sp)
                    Text(
                        if (remaining > 0) "Tinggal $remaining sesi lagi" else "Target tercapai!",
                        color = TextMain,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Streak $streak hari", color = Accent, fontSize = 13.sp)
                }
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile("Durasi", (todayWorkouts.sumOf { it.durationSec } / 60).toString(), "mnt", Modifier.weight(1f))
            StatTile("Kalori", todayWorkouts.sumOf { it.calories }.toString(), "kkal", Modifier.weight(1f))
            StatTile("Sesi", todayWorkouts.size.toString(), "hari ini", Modifier.weight(1f))
        }

        Button(
            onClick = onLog,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent)
        ) {
            Text("Catat Workout", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        Text("Terakhir", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (workouts.isEmpty()) {
            Text("Belum ada workout. Mulai catat latihan pertamamu!", color = Muted)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                workouts.take(3).forEach { WorkoutRow(it, today) }
            }
        }
    }
}
