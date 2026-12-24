package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.ReminderType
import com.example.domain.IslamicKnowledgeData
import com.example.domain.IslamicWorshipAndHadithData
import com.example.domain.PrayerTimeCalculator
import java.util.Calendar

private const val CHANNEL_ID = "rafeeq_daily_reminder"
private const val EXTRA_REMINDER_ID = "extra_reminder_id"

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ReminderScheduler.ensureChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val reminderId = intent?.getStringExtra(EXTRA_REMINDER_ID) ?: ReminderType.DAILY_FACT.id
        val dayIdx = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).get(Calendar.DAY_OF_YEAR)

        val (title, body, notifId) = when (reminderId) {
            ReminderType.PRAYER.id -> Triple("مواقيت الصلاة", "لا تنسَ أداء الصلاة في وقتها واطلع على مواقيت مدينتك.", 1002)
            ReminderType.MORNING_ADHKAR.id -> Triple("أذكار الصباح", "ابدأ يومك بحصن المسلم وأذكار الصباح المباركة.", 1003)
            ReminderType.EVENING_ADHKAR.id -> Triple("أذكار المساء", "حان وقت أذكار المساء لتحصين نفسك وبيتك.", 1004)
            ReminderType.DAILY_WIRD.id -> Triple("الورد اليومي", "تذكير هادئ لإنجاز وردك اليومي من القرآن والذكر.", 1005)
            ReminderType.QURAN_READING.id -> Triple("قراءة القرآن الكريم", "افتح مصحفك واستكمل صفحتك الأخيرة اليوم.", 1006)
            ReminderType.HADITH_DAY.id -> {
                val h = IslamicWorshipAndHadithData.hadiths[dayIdx % IslamicWorshipAndHadithData.hadiths.size]
                Triple("حديث اليوم • ${h.topicAr}", h.textAr, 1007)
            }
            ReminderType.DUA_DAY.id -> {
                val d = IslamicWorshipAndHadithData.adhkarList.firstOrNull { it.isPropheticMaathur }
                Triple("دعاء اليوم", d?.textAr ?: "اللهم آتنا في الدنيا حسنة وفي الآخرة حسنة وقنا عذاب النار.", 1008)
            }
            ReminderType.FRIDAY.id -> Triple("يوم الجمعة المبارك", "تذكير بسورة الكهف والإكثار من الصلاة على النبي ﷺ.", 1009)
            ReminderType.RAMADAN.id -> Triple("رمضان والسحور والإفطار", "تحقق من أوقات الإمساك والفجر والمغرب في جدول رمضان.", 1010)
            ReminderType.OCCASIONS.id -> Triple("المناسبات الإسلامية", "اطّلع على المناسبات الهجرية القادمة والأعمال المستحبة.", 1011)
            else -> {
                val fact = IslamicKnowledgeData.dailyFacts[dayIdx % IslamicKnowledgeData.dailyFacts.size]
                Triple("رفيق الدين • معلومة اليوم", "${fact.titleAr}\n${fact.benefitAr}", 1001)
            }
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }
}

object ReminderScheduler {
    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تذكيرات رفيق الدين",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "تنبيهات اختيارية للصلاة والأذكار والقرآن ومعلومة اليوم والمناسبات"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleDaily(context: Context, hour: Int, minute: Int) {
        scheduleReminder(context, ReminderType.DAILY_FACT, hour, minute)
    }

    fun cancelDaily(context: Context) {
        cancelReminder(context, ReminderType.DAILY_FACT)
    }

    fun scheduleReminder(context: Context, type: ReminderType, hour: Int, minute: Int) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, type.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.ordinal + 2000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cal = Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ).apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val interval = if (type == ReminderType.FRIDAY) AlarmManager.INTERVAL_DAY * 7 else AlarmManager.INTERVAL_DAY
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            interval,
            pendingIntent
        )
    }

    fun cancelReminder(context: Context, type: ReminderType) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, DailyReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_ID, type.id)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.ordinal + 2000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
