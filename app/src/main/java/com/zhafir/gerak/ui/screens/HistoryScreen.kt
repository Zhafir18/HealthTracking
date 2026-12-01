package com.zhafir.gerak.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zhafir.gerak.data.Workout
import com.zhafir.gerak.domain.toLocalDate
import com.zhafir.gerak.domain.weekStart
import com.zhafir.gerak.ui.components.ScreenTitle
import com.zhafir.gerak.ui.components.WorkoutRow
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.OnAccent
import com.zhafir.gerak.ui.theme.Panel
import java.time.LocalDate

private val filters = listOf("Semua", "Minggu ini", "Bulan ini")

@Composable
fun HistoryScreen(workouts: List<Workout>, onDelete: (Workout) -> Unit) {
    var filter by rememberSaveable { mutableStateOf(0) }
    val today = LocalDate.now()
    val weekStart = weekStart(today)
    val shown = workouts.filter {
        val date = it.timestamp.toLocalDate()
        when (filter) {
            1 -> !date.isBefore(weekStart)
            2 -> date.year == today.year && date.month == today.month
            else -> true
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { ScreenTitle("Riwayat") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                filters.forEachIndexed { index, name ->
                    FilterChip(
                        selected = filter == index,
                        onClick = { filter = index },
                        label = { Text(name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Accent,
                            selectedLabelColor = OnAccent,
                            containerColor = Panel,
                            labelColor = Muted
                        )
                    )
                }
            }
        }
        if (shown.isEmpty()) {
            item { Text("Belum ada workout untuk filter ini.", color = Muted) }
        }
        items(shown, key = { it.id }) { workout ->
            WorkoutRow(workout, today) {
                IconButton(onClick = { onDelete(workout) }, modifier = Modifier.padding(0.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus workout", tint = Muted)
                }
            }
        }
    }
}
