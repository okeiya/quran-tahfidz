package com.example.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(context).settings.first()
                if (prefs.globalReminderEnabled) {
                    DailyReminderScheduler.scheduleDailyReminder(
                        context = context,
                        hour = prefs.globalReminderHour,
                        minute = prefs.globalReminderMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
