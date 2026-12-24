package com.example.ui.screens

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface as AndroidSurface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PrayerAlarmKeys
import com.example.data.local.PrayerAlarmPref
import com.example.data.local.PrayerAlertMode
import com.example.data.local.PrayerSlotAlert
import com.example.domain.DailyPrayerTimes
import com.example.domain.EgyptCitiesData
import com.example.domain.PrayerTimeCalculator
import com.example.notifications.AdhanAlarmManager
import com.example.ui.components.ErrorBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.Gold500
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PrayerQiblaScreen(
    selectedCityId: String,
    prayerTimes: DailyPrayerTimes,
    isLoading: Boolean,
    errorAr: String?,
    alertMode: PrayerAlertMode = PrayerAlertMode.NOTIFICATION,
    prayerAlarms: Map<String, PrayerAlarmPref> = PrayerAlarmKeys.ALL_KEYS.associateWith { PrayerAlarmPref() },
    onSelectCity: (String) -> Unit,
    onChangeAlertMode: (PrayerAlertMode) -> Unit = {},
    onUpdatePrayerAlarm: (prayerKey: String, enabled: Boolean, mode: PrayerSlotAlert) -> Unit = { _, _, _ -> },
    onRefresh: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val city = remember(selectedCityId) { EgyptCitiesData.findById(selectedCityId) }
    var tabIdx by remember { mutableIntStateOf(0) } // 0 = مواقيت اليوم, 1 = القبلة, 2 = التقويم والتحويل
    var showCityPicker by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    val (nextSlot, remainingSecs) = remember(prayerTimes, nowMillis / 1000L) {
        PrayerTimeCalculator.nextPrayer(prayerTimes, nowMillis)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SectionHeaderRow(
            titleAr = "مواقيت الصلاة والقبلة",
            subtitleAr = "${prayerTimes.governorateAr} • ${prayerTimes.cityNameAr}",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { showCityPicker = true }) {
                    Icon(Icons.Rounded.LocationCity, contentDescription = "تغيير المدينة", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تحديث يدوي", tint = MaterialTheme.colorScheme.primary)
                }
            }
        )

        if (isLoading) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

        TabRow(selectedTabIndex = tabIdx) {
            Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("مواقيت اليوم") })
            Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("القبلة") })
            Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("التقويم والتحويل") })
        }

        when (tabIdx) {
            0 -> PrayerTimingsTab(
                context = context,
                prayerTimes = prayerTimes,
                errorAr = errorAr,
                nextSlot = nextSlot,
                remainingSecs = remainingSecs,
                nowMillis = nowMillis,
                alertMode = alertMode,
                prayerAlarms = prayerAlarms,
                onChangeAlertMode = onChangeAlertMode,
                onUpdatePrayerAlarm = onUpdatePrayerAlarm,
                onRefresh = onRefresh
            )
            1 -> QiblaCompassTab(context, city.nameAr, city.latitude, city.longitude)
            2 -> CalendarAndConverterTab()
        }
    }

    if (showCityPicker) {
        var gov by remember { mutableStateOf(city.governorateAr) }
        var pickedId by remember { mutableStateOf(city.id) }
        val list = remember(gov) { EgyptCitiesData.citiesIn(gov) }
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = { Text("اختيار المحافظة والمدينة") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CityGovernorateGrid(
                            governorates = EgyptCitiesData.governorates,
                            selectedGov = gov,
                            onSelect = { newGov ->
                                gov = newGov
                                EgyptCitiesData.citiesIn(newGov).firstOrNull()?.let { pickedId = it.id }
                            }
                        )
                    }
                    items(list, key = { it.id }) { c ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { pickedId = c.id },
                            shape = RoundedCornerShape(10.dp),
                            color = if (pickedId == c.id) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        ) {
                            Text(c.nameAr, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSelectCity(pickedId)
                    showCityPicker = false
                }) { Text("اعتماد المدينة") }
            },
            dismissButton = {
                TextButton(onClick = { showCityPicker = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun PrayerTimingsTab(
    context: Context,
    prayerTimes: DailyPrayerTimes,
    errorAr: String?,
    nextSlot: com.example.domain.PrayerTimeSlot,
    remainingSecs: Long,
    nowMillis: Long,
    alertMode: PrayerAlertMode,
    prayerAlarms: Map<String, PrayerAlarmPref>,
    onChangeAlertMode: (PrayerAlertMode) -> Unit,
    onUpdatePrayerAlarm: (prayerKey: String, enabled: Boolean, mode: PrayerSlotAlert) -> Unit,
    onRefresh: () -> Unit
) {
    val canExact = remember(nowMillis / 5000L) { AdhanAlarmManager.canScheduleExactAlarms(context) }
    val canFullScreen = remember(nowMillis / 5000L) { AdhanAlarmManager.canUseFullScreenIntent(context) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        errorAr?.let { err -> item { ErrorBanner(messageAr = err, onRetry = onRefresh) } }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(prayerTimes.hijriDisplayAr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(prayerTimes.gregorianDisplayAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("الصلاة القادمة", style = MaterialTheme.typography.labelSmall)
                            Text(nextSlot.nameAr, style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(nextSlot.timeDisplayAr, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Text("متبقّي ${PrayerTimeCalculator.formatCountdown(remainingSecs)}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        items(prayerTimes.slots, key = { it.key }) { slot ->
            val isNext = slot.key == nextSlot.key
            val alarmKey = slot.key.lowercase()
            val supportsAlarm = alarmKey in PrayerAlarmKeys.ALL_KEYS
            val alarmPref = prayerAlarms[alarmKey] ?: PrayerAlarmPref()

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (isNext) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        if (isNext) 1.5.dp else 1.dp,
                        if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(slot.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(slot.timeDisplayAr, style = MaterialTheme.typography.titleMedium, color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            if (supportsAlarm) {
                                Switch(
                                    checked = alarmPref.enabled,
                                    onCheckedChange = { onUpdatePrayerAlarm(alarmKey, it, alarmPref.mode) },
                                    modifier = Modifier.testTag("prayer_alarm_switch_$alarmKey")
                                )
                            }
                        }
                    }
                    if (supportsAlarm && alarmPref.enabled) {
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(PrayerSlotAlert.entries) { mode ->
                                FilterChip(
                                    selected = alarmPref.mode == mode,
                                    onClick = { onUpdatePrayerAlarm(alarmKey, true, mode) },
                                    label = { Text(mode.labelAr, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text("إعدادات تنبيهات الأذان وشاشة القفل (Android 12–14)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        "• المنبّه الدقيق (Exact Alarm): ${if (canExact) "مُفعّل ✓" else "غير مُفعّل — قد يتأخر الأذان قليلًا"}\n" +
                            "• شاشة الأذان الكاملة فوق القفل: ${if (canFullScreen) "مسموح ✓" else "يحتاج تفعيل من إعدادات النظام"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!canExact) {
                            OutlinedButton(
                                onClick = {
                                    AdhanAlarmManager.openExactAlarmSettingsIntent(context)?.let {
                                        runCatching { context.startActivity(it) }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("تفعيل المنبّه الدقيق") }
                        }
                        if (!canFullScreen) {
                            OutlinedButton(
                                onClick = {
                                    AdhanAlarmManager.openFullScreenIntentSettings(context)?.let {
                                        runCatching { context.startActivity(it) }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("إذن شاشة القفل") }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            AdhanAlarmManager.showAdhanNotification(
                                context,
                                nextSlot.key.lowercase(),
                                nextSlot.nameAr,
                                nextSlot.timeDisplayAr,
                                PrayerSlotAlert.FULL_ADHAN
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("test_adhan_screen_button")
                    ) {
                        Text("تجربة إشعار وشاشة الأذان الآن")
                    }
                    Text(
                        "ملاحظة صادقة: يستخدم وضع «أذان كامل» نغمة المنبّه الافتراضية للهاتف دون تضمين ملف صوتي خارجي، ويعتمد ظهور الشاشة فوق القفل على صلاحيات البطارية وإعدادات جهازك.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            val isStale = PrayerTimeCalculator.needsRefresh(prayerTimes.dateIso, prayerTimes.lastUpdatedMillis, nowMillis)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("طريقة الحساب: ${prayerTimes.methodLabelAr}", style = MaterialTheme.typography.bodySmall)
                    Text("المصدر: ${prayerTimes.sourceLabelAr}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "آخر تحديث: ${PrayerTimeCalculator.formatLastUpdatedArabic(prayerTimes.lastUpdatedMillis)}" +
                            if (isStale) " (يُنصح بالتحديث)" else " (محدّثة لليوم)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isStale) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "التحديث المستهدف يوميًا: 12:00 ظهرًا بتوقيت القاهرة (يراعي التوقيت الصيفي تلقائيًا) دون استخدام GPS.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassTab(context: Context, cityNameAr: String, lat: Double, lon: Double) {
    val qiblaBearing = remember(lat, lon) { PrayerTimeCalculator.qiblaBearingDegrees(lat, lon) }
    val distanceKm = remember(lat, lon) { PrayerTimeCalculator.distanceToKaabaKm(lat, lon) }
    // Convert magnetic north to true geographic north using Android GeomagneticField for the selected city coordinates
    val declinationDeg = remember(lat, lon) {
        runCatching {
            GeomagneticField(lat.toFloat(), lon.toFloat(), 0f, System.currentTimeMillis()).declination
        }.getOrDefault(0f)
    }

    var smoothedTrueAzimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(false) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_HIGH) }
    var usingFallbackAccelMag by remember { mutableStateOf(false) }

    DisposableEffect(context, declinationDeg) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        hasCompassSensor = rotationSensor != null || (accelSensor != null && magSensor != null)
        usingFallbackAccelMag = rotationSensor == null && accelSensor != null && magSensor != null

        var hasInitAngle = false
        val accelReading = FloatArray(3)
        val magReading = FloatArray(3)
        var hasAccel = false
        var hasMag = false

        fun updateAzimuthFromMatrix(rotMatrix: FloatArray) {
            val remappedMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: AndroidSurface.ROTATION_0
            val (axisX, axisY) = when (rotation) {
                AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remappedMatrix)
            SensorManager.getOrientation(remappedMatrix, orientation)
            val magneticAzimuth = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
            val trueAzimuth = (magneticAzimuth + declinationDeg + 360f) % 360f

            // Circular shortest-arc low-pass smoothing to eliminate jitter across 0°/360°
            if (!hasInitAngle) {
                smoothedTrueAzimuth = trueAzimuth
                hasInitAngle = true
            } else {
                var diff = trueAzimuth - smoothedTrueAzimuth
                if (diff > 180f) diff -= 360f
                if (diff < -180f) diff += 360f
                smoothedTrueAzimuth = (smoothedTrueAzimuth + diff * 0.16f + 360f) % 360f
            }
        }

        val listener = object : SensorEventListener {
            val rotMatrix = FloatArray(9)
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        updateAzimuthFromMatrix(rotMatrix)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, accelReading, 0, 3)
                        hasAccel = true
                        if (hasMag && SensorManager.getRotationMatrix(rotMatrix, null, accelReading, magReading)) {
                            updateAzimuthFromMatrix(rotMatrix)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, magReading, 0, 3)
                        hasMag = true
                        if (hasAccel && SensorManager.getRotationMatrix(rotMatrix, null, accelReading, magReading)) {
                            updateAzimuthFromMatrix(rotMatrix)
                        }
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_ROTATION_VECTOR || sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    sensorAccuracy = accuracy
                }
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val arrowRotation = (qiblaBearing.toFloat() - smoothedTrueAzimuth + 360f) % 360f
    val angularOffset = if (arrowRotation > 180f) 360f - arrowRotation else arrowRotation
    val isAligned = hasCompassSensor && angularOffset <= 6f
    val primaryColor = if (isAligned) Color(0xFF1F9D68) else MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    val needsCalibration = hasCompassSensor &&
        (sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
            sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_LOW)

    val accuracyLabel = when (sensorAccuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة المستشعر: عالية ✓"
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة المستشعر: متوسطة"
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "دقة المستشعر: منخفضة — يُنصح بالمعايرة"
        else -> "دقة المستشعر: غير مستقرة — أبعد الهاتف عن المعادن"
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("اتجاه القبلة من $cityNameAr", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(6.dp))
                    // Always show accurate mathematical bearing independent of compass sensor
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "زاوية القبلة الدقيقة من الشمال الجغرافي: ${qiblaBearing.roundToInt()}°",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "المسافة إلى الكعبة: $distanceKm كم • تصحيح الانحراف المغناطيسي: ${String.format(java.util.Locale.US, "%+.1f°", declinationDeg)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    if (isAligned) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF1F9D68))
                            Text("الهاتف متجه الآن نحو القبلة بإذن الله", color = Color(0xFF1F9D68), fontWeight = FontWeight.Bold)
                        }
                    }

                    Box(modifier = Modifier.size(230.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f - 8.dp.toPx()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(
                                color = if (isAligned) Color(0xFF1F9D68).copy(alpha = 0.7f) else outlineColor.copy(alpha = 0.45f),
                                radius = r,
                                style = Stroke(if (isAligned) 3.5.dp.toPx() else 2.dp.toPx())
                            )
                            for (deg in 0 until 360 step 30) {
                                val rad = Math.toRadians(deg.toDouble())
                                val inner = if (deg % 90 == 0) r - 14.dp.toPx() else r - 7.dp.toPx()
                                drawLine(
                                    color = if (deg == 0) Gold500 else outlineColor,
                                    start = Offset(center.x + (inner * sin(rad)).toFloat(), center.y - (inner * cos(rad)).toFloat()),
                                    end = Offset(center.x + (r * sin(rad)).toFloat(), center.y - (r * cos(rad)).toFloat()),
                                    strokeWidth = if (deg % 90 == 0) 2.5.dp.toPx() else 1.2.dp.toPx()
                                )
                            }
                            rotate(degrees = if (hasCompassSensor) arrowRotation else qiblaBearing.toFloat(), pivot = center) {
                                drawLine(
                                    color = primaryColor,
                                    start = center,
                                    end = Offset(center.x, center.y - r + 18.dp.toPx()),
                                    strokeWidth = 5.5.dp.toPx()
                                )
                                drawCircle(color = Gold500, radius = 9.dp.toPx(), center = Offset(center.x, center.y - r + 18.dp.toPx()))
                            }
                            drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = center)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    if (hasCompassSensor) {
                        Text(
                            "اتجاه الهاتف الحالي: ${smoothedTrueAzimuth.roundToInt()}° • الفرق عن القبلة: ${angularOffset.roundToInt()}°",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (needsCalibration) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (needsCalibration) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                                Text(
                                    text = accuracyLabel + if (usingFallbackAccelMag) " (مستشعر التسارع والمغناطيس)" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (needsCalibration) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "لأفضل دقة: ضع الهاتف أفقيًا بعيدًا عن المعادن والأجهزة الكهربائية. إذا لاحظت اهتزازًا أو انحرافًا، حرّك الهاتف على شكل رقم 8 عدة مرات لإعادة المعايرة. لا يطلب التطبيق إذن GPS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            "لا يتوفر مستشعر بوصلة في هذا الجهاز؛ يُعرض الاتجاه الرياضي الثابت ${qiblaBearing.roundToInt()}° من الشمال الجغرافي وفق مدينتك المختارة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarAndConverterTab() {
    val todayCal = remember { Calendar.getInstance(PrayerTimeCalculator.CAIRO_TZ) }
    var viewYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var viewMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH) + 1) }

    val days = remember(viewYear, viewMonth) {
        PrayerTimeCalculator.buildGregorianMonthCalendar(viewYear, viewMonth)
    }

    var toHijriMode by remember { mutableStateOf(true) }
    var yearInput by remember { mutableStateOf(viewYear.toString()) }
    var monthInput by remember { mutableStateOf(viewMonth.toString()) }
    var dayInput by remember { mutableStateOf(todayCal.get(Calendar.DAY_OF_MONTH).toString()) }

    val convertedText = remember(toHijriMode, yearInput, monthInput, dayInput) {
        val y = yearInput.toIntOrNull()
        val m = monthInput.toIntOrNull()
        val d = dayInput.toIntOrNull()
        if (y == null || m == null || d == null || m !in 1..12 || d !in 1..31) {
            "أدخل يومًا وشهرًا وسنة صحيحة للتحويل."
        } else if (toHijriMode) {
            PrayerTimeCalculator.gregorianToHijri(y, m, d).formatArabic()
        } else {
            PrayerTimeCalculator.hijriToGregorian(y, m, d.coerceIn(1, 30)).formatArabic()
        }
    }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "تنبيه مهم: التقويم الهجري والتحويلات مبنية على الحساب الفلكي التقريبي؛ وقد تختلف بعض التواريخ يومًا أو يومين بحسب ثبوت رؤية الهلال الشرعية (دار الإفتاء).",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("محوّل التاريخ الهجري والميلادي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = toHijriMode, onClick = {
                            toHijriMode = true
                            yearInput = viewYear.toString()
                            monthInput = viewMonth.toString()
                            dayInput = todayCal.get(Calendar.DAY_OF_MONTH).toString()
                        }, label = { Text("ميلادي ← هجري") })
                        FilterChip(selected = !toHijriMode, onClick = {
                            toHijriMode = false
                            val h = PrayerTimeCalculator.currentHijriDate()
                            yearInput = h.year.toString()
                            monthInput = h.month.toString()
                            dayInput = h.day.toString()
                        }, label = { Text("هجري ← ميلادي") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dayInput,
                            onValueChange = { if (it.all { c -> c.isDigit() }) dayInput = it },
                            label = { Text("اليوم") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = monthInput,
                            onValueChange = { if (it.all { c -> c.isDigit() }) monthInput = it },
                            label = { Text("الشهر") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = yearInput,
                            onValueChange = { if (it.all { c -> c.isDigit() }) yearInput = it },
                            label = { Text("السنة") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                    Text(
                        "النتيجة: $convertedText",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    if (viewMonth == 1) { viewMonth = 12; viewYear-- } else viewMonth--
                }) { Text("السابق") }
                Text(
                    "${PrayerTimeCalculator.gregorianMonthNamesAr.getOrElse(viewMonth - 1) { "" }} $viewYear",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = {
                    if (viewMonth == 12) { viewMonth = 1; viewYear++ } else viewMonth++
                }) { Text("التالي") }
            }
        }
        items(days, key = { "${it.gregorianYear}_${it.gregorianMonth}_${it.gregorianDay}" }) { d ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (d.isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("${d.gregorianDay} ${PrayerTimeCalculator.gregorianMonthNamesAr.getOrElse(d.gregorianMonth - 1) { "" }}", fontWeight = if (d.isToday) FontWeight.Bold else FontWeight.Normal)
                    Text(d.hijri.formatArabic(), color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
