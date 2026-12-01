package com.zhafir.gerak.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import com.zhafir.gerak.ui.theme.PanelHigh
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

/** Isian durasi: pengguna mengetik menit dan detik sendiri. */
@Composable
private fun DurationInput(
    minutes: String,
    seconds: String,
    onMinutes: (String) -> Unit,
    onSeconds: (String) -> Unit,
    showHint: Boolean
) {
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Durasi", color = Muted, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = minutes,
                    onValueChange = onMinutes,
                    label = { Text("Menit") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = seconds,
                    onValueChange = onSeconds,
                    label = { Text("Detik (0-59)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
            }
            if (showHint) {
                Text("Isi durasi minimal 1 detik.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun LogScreen(
    weightKg: Int,
    onSave: (form: WorkoutForm, note: String) -> Unit
) {
    var sport by rememberSaveable { mutableStateOf(Sports.all.first().name) }
    var minuteText by rememberSaveable { mutableStateOf("30") }
    var secondText by rememberSaveable { mutableStateOf("0") }
    var distance by rememberSaveable { mutableStateOf(Sports.defaultDistance(SportType.Run)) }
    var option by rememberSaveable { mutableStateOf(0) }
    var sets by rememberSaveable { mutableStateOf(12) }
    var goals by rememberSaveable { mutableStateOf(0) }
    var intensity by rememberSaveable { mutableStateOf(1) }
    var note by rememberSaveable { mutableStateOf("") }

    val type = Sports.typeOf(sport)
    val totalSec = (minuteText.toIntOrNull() ?: 0) * 60 + (secondText.toIntOrNull() ?: 0)
    val form = WorkoutForm(
        sport = sport,
        durationSec = totalSec,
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

        DurationInput(
            minutes = minuteText,
            seconds = secondText,
            onMinutes = { text -> minuteText = text.filter { it.isDigit() }.take(3) },
            onSeconds = { text ->
                val digits = text.filter { it.isDigit() }.take(2)
                secondText = if ((digits.toIntOrNull() ?: 0) > 59) "59" else digits
            },
            showHint = totalSec == 0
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
            enabled = totalSec > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Accent,
                contentColor = OnAccent,
                disabledContainerColor = PanelHigh,
                disabledContentColor = Muted
            )
        ) {
            Text("Simpan Workout", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
