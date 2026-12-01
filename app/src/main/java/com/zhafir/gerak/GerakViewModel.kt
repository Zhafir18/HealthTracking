package com.zhafir.gerak

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zhafir.gerak.data.AppDatabase
import com.zhafir.gerak.data.SettingsStore
import com.zhafir.gerak.data.Workout
import com.zhafir.gerak.domain.Sports
import com.zhafir.gerak.domain.WorkoutForm
import com.zhafir.gerak.reminder.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GerakViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).workoutDao()
    private val store = SettingsStore(app)

    val workouts: StateFlow<List<Workout>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val goal: StateFlow<Int> = store.goal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 4)

    val weightKg: StateFlow<Int> = store.weightKg
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 65)

    val reminders: StateFlow<List<Boolean>> = store.reminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), List(3) { false })

    fun saveWorkout(form: WorkoutForm, note: String) {
        viewModelScope.launch {
            val weight = store.weightKg.first()
            dao.insert(
                Workout(
                    sport = form.sport,
                    durationMin = form.durationMin,
                    intensity = form.intensity,
                    calories = Sports.estimate(form, weight),
                    note = note.trim(),
                    timestamp = System.currentTimeMillis(),
                    distanceKm = Sports.distanceKm(form),
                    detail = Sports.detail(form)
                )
            )
        }
    }

    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch { dao.delete(workout) }
    }

    fun setGoal(value: Int) {
        viewModelScope.launch { store.setGoal(value.coerceIn(1, 14)) }
    }

    fun setWeight(value: Int) {
        viewModelScope.launch { store.setWeight(value.coerceIn(30, 200)) }
    }

    fun setReminder(index: Int, enabled: Boolean) {
        viewModelScope.launch { store.setReminder(index, enabled) }
        ReminderScheduler.update(getApplication(), index, enabled)
    }
}
