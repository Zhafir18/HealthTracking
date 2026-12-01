package com.zhafir.gerak.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class ReminderSlot(val hour: Int, val minute: Int, val label: String) {
    val timeText: String get() = "%02d:%02d".format(hour, minute)
}

object ReminderScheduler {
    val slots = listOf(
        ReminderSlot(6, 0, "Pengingat pagi"),
        ReminderSlot(17, 30, "Pengingat sore"),
        ReminderSlot(20, 0, "Pengingat malam")
    )

    fun update(context: Context, index: Int, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        val name = "reminder_$index"
        if (!enabled) {
            workManager.cancelUniqueWork(name)
            return
        }
        val slot = slots[index]
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, slot.hour)
            set(Calendar.MINUTE, slot.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val delay = next.timeInMillis - now.timeInMillis
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(name, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}
