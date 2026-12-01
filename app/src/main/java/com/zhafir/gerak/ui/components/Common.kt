package com.zhafir.gerak.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.zhafir.gerak.ui.theme.OnAccent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhafir.gerak.data.Workout
import com.zhafir.gerak.domain.Sports
import com.zhafir.gerak.domain.dayLabel
import com.zhafir.gerak.domain.toLocalDate
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.Panel
import com.zhafir.gerak.ui.theme.PanelHigh
import com.zhafir.gerak.ui.theme.TextMain
import java.time.LocalDate

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier,
        color = Panel,
        shape = RoundedCornerShape(20.dp),
        content = content
    )
}

@Composable
fun ScreenTitle(text: String) {
    Text(
        text = text,
        color = TextMain,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
fun StatTile(label: String, value: String, unit: String = "", modifier: Modifier = Modifier) {
    Panel(modifier) {
        Column(Modifier.padding(14.dp)) {
            Text(label, color = Muted, fontSize = 12.sp)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = TextMain, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                if (unit.isNotEmpty()) {
                    Text(" $unit", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 3.dp))
                }
            }
        }
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    title: String,
    subtitle: String,
    size: Dp = 120.dp
) {
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            val topLeft = Offset(stroke / 2, stroke / 2)
            drawArc(
                color = PanelHigh,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = Accent,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
fun WorkoutRow(
    workout: Workout,
    today: LocalDate,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Panel(modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = PanelHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        workout.sport.take(1),
                        color = Accent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(workout.sport, color = TextMain, fontWeight = FontWeight.SemiBold)
                Text(
                    "${dayLabel(workout.timestamp.toLocalDate(), today)} · ${Sports.durationText(workout.durationSec)} · " +
                        workout.detail.ifBlank { Sports.intensities[workout.intensity.coerceIn(0, 2)] },
                    color = Muted,
                    fontSize = 13.sp
                )
            }
            Text("${workout.calories} kkal", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            trailing?.invoke()
        }
    }
}

@Composable
fun gerakChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = Accent,
    selectedLabelColor = OnAccent,
    containerColor = Panel,
    labelColor = Muted
)

/** Kartu dengan nilai besar dan tombol kurang/tambah. */
@Composable
fun Stepper(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Panel(modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(label, color = Muted, fontSize = 13.sp)
                Text(value, color = TextMain, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledIconButton(
                    onClick = onMinus,
                    modifier = Modifier.semantics { contentDescription = "Kurangi $label" },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = PanelHigh, contentColor = TextMain)
                ) { Text("−", fontSize = 22.sp) }
                FilledIconButton(
                    onClick = onPlus,
                    modifier = Modifier.semantics { contentDescription = "Tambah $label" },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = PanelHigh, contentColor = Accent)
                ) { Text("+", fontSize = 22.sp) }
            }
        }
    }
}

/** Judul kecil diikuti deretan chip pilihan tunggal. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OptionChips(
    title: String,
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = Muted, fontSize = 13.sp)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEachIndexed { index, name ->
                FilterChip(
                    selected = selected == index,
                    onClick = { onSelect(index) },
                    label = { Text(name) },
                    colors = gerakChipColors()
                )
            }
        }
    }
}
