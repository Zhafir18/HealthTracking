package com.zhafir.gerak.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhafir.gerak.domain.Sports
import com.zhafir.gerak.ui.components.Panel
import com.zhafir.gerak.ui.components.ScreenTitle
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.OnAccent
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.Outline
import com.zhafir.gerak.ui.theme.Panel as PanelColor
import com.zhafir.gerak.ui.theme.PanelHigh
import com.zhafir.gerak.ui.theme.TextMain

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogScreen(onSave: (sport: String, durationMin: Int, intensity: Int, note: String) -> Unit) {
    var sport by rememberSaveable { mutableStateOf(Sports.all.first().name) }
    var duration by rememberSaveable { mutableStateOf(45) }
    var intensity by rememberSaveable { mutableStateOf(1) }
    var note by rememberSaveable { mutableStateOf("") }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = Accent,
        selectedLabelColor = OnAccent,
        containerColor = PanelColor,
        labelColor = Muted
    )

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ScreenTitle("Catat Workout")

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Jenis olahraga", color = Muted, fontSize = 13.sp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Sports.all.forEach { item ->
                    FilterChip(
                        selected = sport == item.name,
                        onClick = { sport = item.name },
                        label = { Text(item.name) },
                        colors = chipColors
                    )
                }
            }
        }

        Panel(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Durasi", color = Muted, fontSize = 13.sp)
                    Text("$duration menit", color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledIconButton(
                        onClick = { duration = (duration - 5).coerceAtLeast(5) },
                        modifier = Modifier.semantics { contentDescription = "Kurangi 5 menit" },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = PanelHigh, contentColor = TextMain)
                    ) { Text("−", fontSize = 22.sp) }
                    FilledIconButton(
                        onClick = { duration = (duration + 5).coerceAtMost(240) },
                        modifier = Modifier.semantics { contentDescription = "Tambah 5 menit" },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = PanelHigh, contentColor = Accent)
                    ) { Text("+", fontSize = 22.sp) }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Intensitas", color = Muted, fontSize = 13.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Sports.intensities.forEachIndexed { index, name ->
                    FilterChip(
                        selected = intensity == index,
                        onClick = { intensity = index },
                        label = { Text(name) },
                        colors = chipColors,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Panel(Modifier.fillMaxWidth()) {
            Row(
                Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Perkiraan kalori terbakar", color = Muted, fontSize = 14.sp)
                Text(
                    "${Sports.estimate(sport, duration, intensity)} kkal",
                    color = Accent,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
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
                onSave(sport, duration, intensity, note)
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
