package com.example.notifications

import android.app.KeyguardManager
import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PrayerSlotAlert
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.Emerald900
import com.example.ui.theme.Emerald950
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.RafeeqTheme

/**
 * Full-screen Adhan / Prayer Alarm screen supporting lock-screen display on Android 12–14.
 * Uses the device's system alarm ringtone (disclosed honestly — no fabricated studio Adhan file bundled).
 */
class AdhanFullScreenActivity : ComponentActivity() {
    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Allow displaying over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            km.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val prayerName = intent.getStringExtra(AdhanAlarmManager.EXTRA_PRAYER_NAME) ?: "الصلاة"
        val prayerTime = intent.getStringExtra(AdhanAlarmManager.EXTRA_PRAYER_TIME).orEmpty()
        val mode = intent.getStringExtra(AdhanAlarmManager.EXTRA_ALERT_MODE)
            ?.let { runCatching { PrayerSlotAlert.valueOf(it) }.getOrNull() }
            ?: PrayerSlotAlert.FULL_ADHAN

        if (mode != PrayerSlotAlert.SILENT) {
            startAlarmTone(mode == PrayerSlotAlert.FULL_ADHAN)
        }

        setContent {
            RafeeqTheme(themeMode = AppThemeMode.EMERALD_DARK) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var muted by remember { mutableStateOf(mode == PrayerSlotAlert.SILENT) }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Emerald950)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(Emerald900)
                                    .border(2.dp, Gold500, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Mosque,
                                    contentDescription = null,
                                    tint = Gold400,
                                    modifier = Modifier.size(48.dp)
                                )
                            }

                            Text(
                                text = "الله أكبر، الله أكبر",
                                fontFamily = AmiriFontFamily,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = Gold400,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "حان الآن موعد صلاة $prayerName",
                                fontFamily = AmiriFontFamily,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            if (prayerTime.isNotBlank()) {
                                Text(
                                    text = prayerTime,
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Emerald900,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "«اللَّهُمَّ رَبَّ هَٰذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ»\n(نغمة المنبّه الافتراضية للهاتف — لا يتضمن التطبيق ملف أذان خارجي مضمّن.)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }

                            Spacer(Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        stopAlarmTone()
                                        muted = true
                                    },
                                    enabled = !muted,
                                    modifier = Modifier.weight(1f).height(52.dp)
                                ) {
                                    Icon(Icons.Rounded.VolumeOff, contentDescription = null)
                                    Text(if (muted) "مكتوم" else "كتم الصوت", modifier = Modifier.padding(start = 6.dp))
                                }

                                Button(
                                    onClick = {
                                        stopAlarmTone()
                                        finish()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold500, contentColor = Emerald950),
                                    modifier = Modifier.weight(1f).height(52.dp)
                                ) {
                                    Icon(Icons.Rounded.NotificationsOff, contentDescription = null)
                                    Text("إيقاف", modifier = Modifier.padding(start = 6.dp), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun startAlarmTone(useAlarmUri: Boolean) {
        runCatching {
            val uri = if (useAlarmUri) {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }
            ringtone = RingtoneManager.getRingtone(applicationContext, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                play()
            }
        }
    }

    private fun stopAlarmTone() {
        runCatching { ringtone?.stop() }
        ringtone = null
    }

    override fun onDestroy() {
        stopAlarmTone()
        super.onDestroy()
    }
}
