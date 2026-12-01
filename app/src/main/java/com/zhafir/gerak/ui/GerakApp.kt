package com.zhafir.gerak.ui

import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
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

private enum class Dest(val route: String, val label: String, val icon: ImageVector) {
    Home("home", "Beranda", Icons.Filled.Home),
    Log("log", "Catat", Icons.Filled.AddCircle),
    History("history", "Riwayat", Icons.Filled.History),
    Stats("stats", "Statistik", Icons.Filled.BarChart),
    Goals("goals", "Target", Icons.Filled.Flag)
}

private fun NavHostController.navigateTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun GerakApp(vm: GerakViewModel = viewModel()) {
    val workouts by vm.workouts.collectAsStateWithLifecycle()
    val goal by vm.goal.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()

    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            NavigationBar(containerColor = NavBar) {
                Dest.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true,
                        onClick = { nav.navigateTab(dest.route) },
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
        NavHost(
            navController = nav,
            startDestination = Dest.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Dest.Home.route) {
                HomeScreen(
                    workouts = workouts,
                    goal = goal,
                    onLog = { nav.navigateTab(Dest.Log.route) }
                )
            }
            composable(Dest.Log.route) {
                LogScreen(
                    onSave = { sport, duration, intensity, note ->
                        vm.saveWorkout(sport, duration, intensity, note)
                        nav.navigateTab(Dest.History.route)
                    }
                )
            }
            composable(Dest.History.route) {
                HistoryScreen(workouts = workouts, onDelete = vm::deleteWorkout)
            }
            composable(Dest.Stats.route) {
                StatsScreen(workouts = workouts)
            }
            composable(Dest.Goals.route) {
                GoalsScreen(
                    workouts = workouts,
                    goal = goal,
                    reminders = reminders,
                    onGoalChange = vm::setGoal,
                    onReminderChange = vm::setReminder
                )
            }
        }
    }
}
