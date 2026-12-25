package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.example.R
import com.example.data.local.PrayerAlarmKeys
import com.example.data.local.PrayerAlarmPref
import com.example.data.local.PrayerSlotAlert
import com.example.domain.DailyPrayerTimes
import com.example.domain.PrayerTimeCalculator
import java.util.Calendar

/**
 * Exact alarm scheduler for independent per-prayer Adhan / short alerts.
 * Strictly honors Android 12–14 SCHEDULE_EXACT_ALARM & USE_FULL_SCREEN_INTENT permissions.
 */
object AdhanAlarmManager {
    const val CHANNEL_ID = "rafeeq_adhan_alarm_channel"
    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val EXTRA_PRAYER_TIME = "extra_prayer_time"
    const val EXTRA_ALERT_MODE = "extra_alert_mode"

    private fun requestCodeFor(key: String): Int = 4100 + PrayerAlarmKeys.ALL_KEYS.indexOf(key).coerceAtLeast(0)

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "تنبيهات الأذان ومواقيت الصلاة",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "إشعارات وتنبيهات الأذان المستقلة لكل صلاة (مع شاشة تنبيه كاملة عند السماح)"
                    enableVibration(true)
                    setSound(null, null) // Sound managed explicitly inside AdhanFullScreenActivity / Receiver
                }
                nm.createNotificationChannel(ch)
            }
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.canScheduleExactAlarms() else true
    }

    fun canUseFullScreenIntent(context: Context): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            nm.canUseFullScreenIntent()
        } else {
            true
        }
    }

    fun openExactAlarmSettingsIntent(context: Context): Intent? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else null

    fun openFullScreenIntentSettings(context: Context): Intent? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                data = android.net.Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        } else null

    fun rescheduleAll(
        context: Context,
        prayerTimes: DailyPrayerTimes,
        prefsMap: Map<String, PrayerAlarmPref>
    ) {
        ensureChannel(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ)

        PrayerAlarmKeys.ALL_KEYS.forEach { key ->
            val pref = prefsMap[key] ?: PrayerAlarmPref()
            cancelPrayer(context, key)
            if (!pref.enabled) return@forEach

            val slot = prayerTimes.slots.firstOrNull { it.key == key } ?: return@forEach
            val target = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).apply {
                set(Calendar.HOUR_OF_DAY, slot.minutesFromMidnight / 60)
                set(Calendar.MINUTE, slot.minutesFromMidnight % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis + 1500L) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_KEY, key)
                putExtra(EXTRA_PRAYER_NAME, slot.nameAr)
                putExtra(EXTRA_PRAYER_TIME, slot.timeDisplayAr)
                putExtra(EXTRA_ALERT_MODE, pref.mode.name)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                requestCodeFor(key),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            runCatching {
                if (canScheduleExactAlarms(context)) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pending)
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pending)
                }
            }
        }
    }

    fun cancelPrayer(context: Context, key: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AdhanAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCodeFor(key),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        am.cancel(pending)
    }

    /** Triggers a safe immediate test notification/full-screen preview for the user to verify on phone. */
    fun showAdhanNotification(
        context: Context,
        prayerKey: String,
        prayerNameAr: String,
        prayerTimeAr: String,
        mode: PrayerSlotAlert
    ) {
        ensureChannel(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val fullScreenIntent = Intent(context, AdhanFullScreenActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_PRAYER_KEY, prayerKey)
            putExtra(EXTRA_PRAYER_NAME, prayerNameAr)
            putExtra(EXTRA_PRAYER_TIME, prayerTimeAr)
            putExtra(EXTRA_ALERT_MODE, mode.name)
        }
        val fullPending = PendingIntent.getActivity(
            context,
            requestCodeFor(prayerKey) + 50,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("الله أكبر، الله أكبر • صلاة $prayerNameAr")
            .setContentText("حان الآن موعد صلاة $prayerNameAr ($prayerTimeAr) — ${mode.labelAr}")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "الله أكبر، الله أكبر\nحان الآن موعد صلاة $prayerNameAr" +
                        (if (prayerTimeAr.isNotBlank()) " الساعة $prayerTimeAr" else "") +
                        "\nالوضع: ${mode.labelAr}"
                )
            )
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(fullPending)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        if (mode == PrayerSlotAlert.FULL_ADHAN) {
            builder.setFullScreenIntent(fullPending, true)
        } else if (mode == PrayerSlotAlert.SHORT_ALERT) {
            builder.setDefaults(NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_VIBRATE)
        } else {
            builder.setSilent(true)
        }

        nm.notify(requestCodeFor(prayerKey), builder.build())
    }

    private const val GUARD_PREFS = "rafeeq_adhan_guard"
    private const val DUPLICATE_WINDOW_MS = 120_000L

    /** Prevents duplicate firing if the system delivers a prayer alarm twice within 2 minutes. */
    fun shouldFireNow(context: Context, prayerKey: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val prefs = context.getSharedPreferences(GUARD_PREFS, Context.MODE_PRIVATE)
        val lastMs = prefs.getLong("last_fire_$prayerKey", 0L)
        if (nowMs - lastMs in 0 until DUPLICATE_WINDOW_MS) {
            return false
        }
        prefs.edit().putLong("last_fire_$prayerKey", nowMs).apply()
        return true
    }
}

class AdhanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra(AdhanAlarmManager.EXTRA_PRAYER_KEY) ?: return
        if (!AdhanAlarmManager.shouldFireNow(context, key)) {
            return
        }
        val name = intent.getStringExtra(AdhanAlarmManager.EXTRA_PRAYER_NAME) ?: PrayerAlarmKeys.labelAr(key)
        val time = intent.getStringExtra(AdhanAlarmManager.EXTRA_PRAYER_TIME).orEmpty()
        val mode = intent.getStringExtra(AdhanAlarmManager.EXTRA_ALERT_MODE)
            ?.let { runCatching { PrayerSlotAlert.valueOf(it) }.getOrNull() }
            ?: PrayerSlotAlert.FULL_ADHAN

        AdhanAlarmManager.showAdhanNotification(context, key, name, time, mode)
    }
}
