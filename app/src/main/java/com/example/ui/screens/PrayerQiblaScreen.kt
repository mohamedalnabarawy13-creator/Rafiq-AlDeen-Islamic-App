package com.example.ui.screens

import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PrayerAlertMode
import com.example.domain.DailyPrayerTimes
import com.example.domain.EgyptCitiesData
import com.example.domain.PrayerTimeCalculator
import com.example.ui.components.ErrorBanner
import com.example.ui.components.SectionHeaderRow
import com.example.ui.theme.Gold500
import kotlinx.coroutines.delay
import java.util.Calendar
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
    onSelectCity: (String) -> Unit,
    onChangeAlertMode: (PrayerAlertMode) -> Unit = {},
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
            0 -> PrayerTimingsTab(prayerTimes, errorAr, nextSlot, remainingSecs, nowMillis, alertMode, onChangeAlertMode, onRefresh)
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
    prayerTimes: DailyPrayerTimes,
    errorAr: String?,
    nextSlot: com.example.domain.PrayerTimeSlot,
    remainingSecs: Long,
    nowMillis: Long,
    alertMode: PrayerAlertMode,
    onChangeAlertMode: (PrayerAlertMode) -> Unit,
    onRefresh: () -> Unit
) {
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
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(slot.nameAr, style = MaterialTheme.typography.titleMedium, fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium)
                    Text(slot.timeDisplayAr, style = MaterialTheme.typography.titleMedium, color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("وضع تنبيه الصلاة", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrayerAlertMode.entries.forEach { mode ->
                            FilterChip(
                                selected = alertMode == mode,
                                onClick = { onChangeAlertMode(mode) },
                                label = { Text(mode.labelAr) }
                            )
                        }
                    }
                    Text(
                        "ملاحظة صادقة: تلتزم التطبيقات بسياسات Android لتوفير البطارية وإدارة التنبيهات في الخلفية أو على شاشة القفل؛ قد تتأخر الإشعارات غير الحرجة قليلًا في وضع السكون العميق.",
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

    var deviceAzimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        hasCompassSensor = rotationSensor != null

        val listener = object : SensorEventListener {
            val rotMatrix = FloatArray(9)
            val remappedMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: AndroidSurface.ROTATION_0
                val (axisX, axisY) = when (rotation) {
                    AndroidSurface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                    AndroidSurface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                    AndroidSurface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                    else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
                }
                SensorManager.remapCoordinateSystem(rotMatrix, axisX, axisY, remappedMatrix)
                SensorManager.getOrientation(remappedMatrix, orientation)
                val azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
                deviceAzimuthDeg = (azimuth + 360f) % 360f
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    val arrowRotation = (qiblaBearing.toFloat() - deviceAzimuthDeg + 360f) % 360f
    val primaryColor = MaterialTheme.colorScheme.primary
    val outlineColor = MaterialTheme.colorScheme.outline

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("اتجاه القبلة من $cityNameAr", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "الزاوية الرياضية من الشمال الجغرافي: ${qiblaBearing.roundToInt()}° • المسافة: $distanceKm كم",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(20.dp))
                    Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f - 8.dp.toPx()
                            val center = Offset(size.width / 2f, size.height / 2f)
                            drawCircle(color = outlineColor.copy(alpha = 0.45f), radius = r, style = Stroke(2.dp.toPx()))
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
                                    strokeWidth = 5.dp.toPx()
                                )
                                drawCircle(color = Gold500, radius = 8.dp.toPx(), center = Offset(center.x, center.y - r + 18.dp.toPx()))
                            }
                            drawCircle(color = primaryColor, radius = 6.dp.toPx(), center = center)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        if (hasCompassSensor)
                            "تعمل البوصلة بمستشعر الهاتف الفعلي (دون GPS). إن لاحظت عدم استقرار، حرّك الهاتف على شكل رقم 8 بعيدًا عن المعادن لمعايرة المستشعر."
                        else
                            "لا يتوفر مستشعر بوصلة في هذا الجهاز؛ يُعرض الاتجاه الرياضي الثابت ${qiblaBearing.roundToInt()}° من الشمال الجغرافي وفق مدينتك المختارة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
