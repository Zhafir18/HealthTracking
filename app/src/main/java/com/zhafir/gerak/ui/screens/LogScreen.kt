package com.zhafir.gerak.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhafir.gerak.domain.SportType
import com.zhafir.gerak.domain.Sports
import com.zhafir.gerak.domain.WorkoutForm
import com.zhafir.gerak.ui.components.OptionChips
import com.zhafir.gerak.ui.components.Panel
import com.zhafir.gerak.ui.components.ScreenTitle
import com.zhafir.gerak.ui.components.Stepper
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.OnAccent
import java.util.Locale

private val idLocale: Locale = Locale.forLanguageTag("id-ID")

private fun decimal(value: Double) = String.format(idLocale, "%.1f", value)

@Composable
fun LogScreen(
    weightKg: Int,
    onSave: (form: WorkoutForm, note: String) -> Unit
) {
    var sport by rememberSaveable { mutableStateOf(Sports.all.first().name) }
    var duration by rememberSaveable { mutableStateOf(30) }
    var distance by rememberSaveable { mutableStateOf(Sports.defaultDistance(SportType.Run)) }
    var option by rememberSaveable { mutableStateOf(0) }
    var sets by rememberSaveable { mutableStateOf(12) }
    var goals by rememberSaveable { mutableStateOf(0) }
    var intensity by rememberSaveable { mutableStateOf(1) }
    var note by rememberSaveable { mutableStateOf("") }

    val type = Sports.typeOf(sport)
    val form = WorkoutForm(
        sport = sport,
        durationMin = duration,
        distance = distance,
        option = option,
        sets = sets,
        goals = goals,
        intensity = intensity
    )
    val liveInfo = Sports.liveInfo(form)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenTitle("Catat Workout")

        OptionChips(
            title = "Jenis olahraga",
            options = Sports.all.map { it.name },
            selected = Sports.all.indexOfFirst { it.name == sport },
            onSelect = { index ->
                val chosen = Sports.all[index]
                sport = chosen.name
                // Isian spesifik direset supaya tidak terbawa dari olahraga sebelumnya.
                distance = Sports.defaultDistance(chosen.type)
                option = 0
            }
        )

        Stepper(
            label = "Durasi",
            value = "$duration menit",
            onMinus = { duration = (duration - 5).coerceAtLeast(5) },
            onPlus = { duration = (duration + 5).coerceAtMost(300) }
        )

        // Isian khusus sesuai jenis olahraga.
        when (type) {
            SportType.Run -> Stepper(
                label = "Jarak",
                value = "${decimal(distance)} km",
                onMinus = { distance = (distance - 0.5).coerceAtLeast(0.5) },
                onPlus = { distance = (distance + 0.5).coerceAtMost(100.0) }
            )

            SportType.Cycle -> Stepper(
                label = "Jarak",
                value = "${decimal(distance)} km",
                onMinus = { distance = (distance - 1.0).coerceAtLeast(1.0) },
                onPlus = { distance = (distance + 1.0).coerceAtMost(300.0) }
            )

            SportType.Swim -> {
                OptionChips("Gaya renang", Sports.swimStyles, option) { option = it }
                Stepper(
                    label = "Jarak",
                    value = "${distance.toInt()} m",
                    onMinus = { distance = (distance - 50.0).coerceAtLeast(50.0) },
                    onPlus = { distance = (distance + 50.0).coerceAtMost(10000.0) }
                )
            }

            SportType.Gym -> {
                OptionChips("Fokus latihan", Sports.gymFocus, option) { option = it }
                Stepper(
                    label = "Jumlah set",
                    value = "$sets set",
                    onMinus = { sets = (sets - 1).coerceAtLeast(1) },
                    onPlus = { sets = (sets + 1).coerceAtMost(60) }
                )
                OptionChips("Intensitas", Sports.intensities, intensity) { intensity = it }
            }

            SportType.Futsal -> {
                OptionChips("Jenis sesi", Sports.futsalModes, option) { option = it }
                Stepper(
                    label = "Gol",
                    value = "$goals gol",
                    onMinus = { goals = (goals - 1).coerceAtLeast(0) },
                    onPlus = { goals = (goals + 1).coerceAtMost(30) }
                )
            }

            SportType.Yoga -> OptionChips("Gaya yoga", Sports.yogaStyles, option) { option = it }

            SportType.Other -> OptionChips("Intensitas", Sports.intensities, intensity) { intensity = it }
        }

        Panel(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (liveInfo != null) {
                    Text(liveInfo, color = Muted, fontSize = 14.sp)
                }
                Text("Perkiraan kalori terbakar", color = Muted, fontSize = 14.sp)
                Text(
                    "${Sports.estimate(form, weightKg)} kkal",
                    color = Accent,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Dihitung dari berat badan $weightKg kg", color = Muted, fontSize = 12.sp)
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Catatan (opsional)") },
            placeholder = { Text("Misal: rute pagi di taman") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Button(
            onClick = {
                onSave(form, note)
                note = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = OnAccent)
        ) {
            Text("Simpan Workout", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
