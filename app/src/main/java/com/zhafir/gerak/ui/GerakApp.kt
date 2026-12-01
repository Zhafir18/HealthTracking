package com.zhafir.gerak.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zhafir.gerak.GerakViewModel
import com.zhafir.gerak.ui.screens.GoalsScreen
import com.zhafir.gerak.ui.screens.HistoryScreen
import com.zhafir.gerak.ui.screens.HomeScreen
import com.zhafir.gerak.ui.screens.LogScreen
import com.zhafir.gerak.ui.screens.StatsScreen
import com.zhafir.gerak.ui.theme.Accent
import com.zhafir.gerak.ui.theme.Bg
import com.zhafir.gerak.ui.theme.Muted
import com.zhafir.gerak.ui.theme.NavBar
import com.zhafir.gerak.ui.theme.PanelHigh
import kotlinx.coroutines.launch

private enum class Dest(val label: String, val icon: ImageVector) {
    Home("Beranda", Icons.Filled.Home),
    Log("Catat", Icons.Filled.AddCircle),
    History("Riwayat", Icons.Filled.History),
    Stats("Statistik", Icons.Filled.BarChart),
    Goals("Target", Icons.Filled.Flag)
}

@Composable
fun GerakApp(vm: GerakViewModel = viewModel()) {
    val workouts by vm.workouts.collectAsStateWithLifecycle()
    val goal by vm.goal.collectAsStateWithLifecycle()
    val weightKg by vm.weightKg.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()

    val pagerState = rememberPagerState(pageCount = { Dest.entries.size })
    val scope = rememberCoroutineScope()
    val goTo: (Dest) -> Unit = { dest ->
        scope.launch { pagerState.animateScrollToPage(dest.ordinal) }
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = NavBar) {
                Dest.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = pagerState.currentPage == dest.ordinal,
                        onClick = { goTo(dest) },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Accent,
                            selectedTextColor = Accent,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted,
                            indicatorColor = PanelHigh
                        )
                    )
                }
            }
        }
    ) { padding ->
        // Geser kiri/kanan untuk pindah tab; animasi geser dibawa oleh pager.
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            beyondViewportPageCount = 1
        ) { page ->
            when (Dest.entries[page]) {
                Dest.Home -> HomeScreen(
                    workouts = workouts,
                    goal = goal,
                    onLog = { goTo(Dest.Log) }
                )

                Dest.Log -> LogScreen(
                    weightKg = weightKg,
                    onSave = { form, note ->
                        vm.saveWorkout(form, note)
                        goTo(Dest.History)
                    }
                )

                Dest.History -> HistoryScreen(workouts = workouts, onDelete = vm::deleteWorkout)

                Dest.Stats -> StatsScreen(workouts = workouts)

                Dest.Goals -> GoalsScreen(
                    workouts = workouts,
                    goal = goal,
                    reminders = reminders,
                    weightKg = weightKg,
                    onGoalChange = vm::setGoal,
                    onWeightChange = vm::setWeight,
                    onReminderChange = vm::setReminder
                )
            }
        }
    }
}
