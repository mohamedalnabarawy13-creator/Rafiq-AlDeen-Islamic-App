package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.UserPreferencesRepository
import com.example.domain.EgyptCitiesData
import com.example.domain.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Reschedules independent per-prayer Adhan alarms after device reboot or timezone/time changes.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = UserPreferencesRepository(context.applicationContext)
                val prefs = repo.prefsFlow.first()
                val city = EgyptCitiesData.findById(prefs.cityId)
                val daily = PrayerTimeCalculator.calculateLocal(city)
                AdhanAlarmManager.rescheduleAll(context.applicationContext, daily, prefs.prayerAlarms)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
