package com.zhafir.gerak.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.zhafir.gerak.data.Workout
import com.zhafir.gerak.domain.toLocalDate
import com.zhafir.gerak.domain.weekStart
import com.zhafir.gerak.reminder.ReminderScheduler
import com.zhafir.gerak.ui.components.Panel
import com.zhafir.gerak.ui.components.Stepper
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.OnAccent
import com.zhafir.gerak.ui.theme.Outline
import com.zhafir.gerak.ui.theme.PanelHigh
import com.zhafir.gerak.ui.theme.TextMain
import java.time.LocalDate

@Composable
fun GoalsScreen(
    workouts: List<Workout>,
    goal: Int,
    reminders: List<Boolean>,
    weightKg: Int,
    onGoalChange: (Int) -> Unit,
    onWeightChange: (Int) -> Unit,
    onReminderChange: (Int, Boolean) -> Unit
) {
    val context = LocalContext.current
    val start = weekStart(LocalDate.now())
    val weekCount = workouts.count { !it.timestamp.toLocalDate().isBefore(start) }
    val progress = if (goal > 0) (weekCount.toFloat() / goal).coerceIn(0f, 1f) else 0f

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text("Target & Pengingat", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Panel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Target mingguan", color = Muted, fontSize = 13.sp)
                        Text("$goal sesi", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledIconButton(
                            onClick = { onGoalChange(goal - 1) },
                            modifier = Modifier.semantics { contentDescription = "Kurangi target" },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = PanelHigh, contentColor = TextMain)
                        ) { Text("−", fontSize = 22.sp) }
                        FilledIconButton(
                            onClick = { onGoalChange(goal + 1) },
                            modifier = Modifier.semantics { contentDescription = "Tambah target" },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = PanelHigh, contentColor = Accent)
                        ) { Text("+", fontSize = 22.sp) }
                    }
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp)),
                    color = Accent,
                    trackColor = PanelHigh
                )
                Text("$weekCount sesi selesai minggu ini", color = Muted, fontSize = 13.sp)
            }
        }

        Text("Profil", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Stepper(
            label = "Berat badan",
            value = "$weightKg kg",
            onMinus = { onWeightChange(weightKg - 1) },
            onPlus = { onWeightChange(weightKg + 1) }
        )
        Text(
            "Berat badan dipakai untuk menghitung perkiraan kalori tiap olahraga.",
            color = Muted,
            fontSize = 12.sp
        )

        Text("Pengingat latihan", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ReminderScheduler.slots.forEachIndexed { index, slot ->
                val enabled = reminders.getOrElse(index) { false }
                Panel(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(slot.timeText, color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text(slot.label, color = Muted, fontSize = 13.sp)
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { on ->
                                if (on && Build.VERSION.SDK_INT >= 33 &&
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                                    != PackageManager.PERMISSION_GRANTED
                                ) {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                onReminderChange(index, on)
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = Accent,
                                checkedThumbColor = OnAccent,
                                uncheckedTrackColor = Outline,
                                uncheckedThumbColor = TextMain,
                                uncheckedBorderColor = Outline
                            )
                        )
                    }
                }
            }
        }
    }
}
