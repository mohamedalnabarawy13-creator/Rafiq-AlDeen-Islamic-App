package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/**
 * Astronomical prayer time calculator for the Egyptian General Authority of Survey
 * (الهيئة المصرية العامة للمساحة):
 *   - Fajr angle: 19.5°
 *   - Isha angle: 17.5°
 *   - Asr juristic: Standard (Shafi'i / Maliki / Hanbali — shadow factor 1)
 *   - Timezone: Africa/Cairo (automatically honors Egyptian DST via java.util.TimeZone)
 */
object PrayerTimeCalculator {
    private const val FAJR_ANGLE = 19.5
    private const val ISHA_ANGLE = 17.5
    private const val SUNRISE_SUNSET_ANGLE = 0.833
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    const val EGYPT_METHOD_LABEL = "الهيئة المصرية العامة للمساحة • العصر: الشافعي (القياسي)"
    val CAIRO_TZ: TimeZone = TimeZone.getTimeZone("Africa/Cairo")

    fun currentCairoDateIso(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = CAIRO_TZ }
        return sdf.format(Date(nowMillis))
    }

    fun currentCairoDdMmYyyy(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("dd-MM-yyyy", Locale.US).apply { timeZone = CAIRO_TZ }
        return sdf.format(Date(nowMillis))
    }

    fun formatGregorianArabic(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("EEEE d MMMM yyyy", Locale.forLanguageTag("ar-EG")).apply {
            timeZone = CAIRO_TZ
        }
        return sdf.format(Date(nowMillis))
    }

    fun formatLastUpdatedArabic(millis: Long): String {
        if (millis <= 0L) return "لم يتم التحديث بعد"
        val sdf = SimpleDateFormat("d MMMM • hh:mm a", Locale.forLanguageTag("ar-EG")).apply {
            timeZone = CAIRO_TZ
        }
        return sdf.format(Date(millis))
    }

    /**
     * Checks whether the cached prayer times are stale (different Cairo calendar date
     * or past the targeted daily 12:00 PM Cairo refresh mark without refreshing today after noon).
     */
    fun needsRefresh(cachedDateIso: String?, lastUpdatedMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val todayIso = currentCairoDateIso(nowMillis)
        if (cachedDateIso.isNullOrBlank() || cachedDateIso != todayIso) return true
        if (lastUpdatedMillis <= 0L) return true
        val calNow = Calendar.getInstance(CAIRO_TZ).apply { timeInMillis = nowMillis }
        val calUpdated = Calendar.getInstance(CAIRO_TZ).apply { timeInMillis = lastUpdatedMillis }
        val noonPassed = calNow.get(Calendar.HOUR_OF_DAY) >= 12
        val updatedBeforeNoon = calUpdated.get(Calendar.HOUR_OF_DAY) < 12
        return noonPassed && updatedBeforeNoon
    }

    fun calculateLocal(city: EgyptCity, nowMillis: Long = System.currentTimeMillis()): DailyPrayerTimes {
        val cal = Calendar.getInstance(CAIRO_TZ).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val offsetHours = CAIRO_TZ.getOffset(nowMillis) / 3_600_000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (decl, eqt) = sunPosition(jd + 0.5)

        val dhuhrHours = fixHour(12.0 + offsetHours - city.longitude / 15.0 - eqt)
        val fajrHours = dhuhrHours - hourAngle(city.latitude, decl, FAJR_ANGLE)
        val sunriseHours = dhuhrHours - hourAngle(city.latitude, decl, SUNRISE_SUNSET_ANGLE)
        val asrHours = dhuhrHours + asrOffsetHours(city.latitude, decl, shadowFactor = 1.0)
        val maghribHours = dhuhrHours + hourAngle(city.latitude, decl, SUNRISE_SUNSET_ANGLE)
        val ishaHours = dhuhrHours + hourAngle(city.latitude, decl, ISHA_ANGLE)

        val slots = listOf(
            toSlot("fajr", "الفجر", fajrHours),
            toSlot("sunrise", "الشروق", sunriseHours),
            toSlot("dhuhr", "الظهر", dhuhrHours),
            toSlot("asr", "العصر", asrHours),
            toSlot("maghrib", "المغرب", maghribHours),
            toSlot("isha", "العشاء", ishaHours)
        )

        val hijri = gregorianToHijri(year, month, day)
        return DailyPrayerTimes(
            cityNameAr = city.nameAr,
            governorateAr = city.governorateAr,
            dateIso = currentCairoDateIso(nowMillis),
            hijriDisplayAr = hijri.formatArabic(),
            gregorianDisplayAr = formatGregorianArabic(nowMillis),
            slots = slots,
            methodLabelAr = EGYPT_METHOD_LABEL,
            sourceLabelAr = "حساب فلكي محلي دقيق (وفق الهيئة المصرية)",
            lastUpdatedMillis = nowMillis,
            isFromNetwork = false
        )
    }

    /**
     * Finds the next upcoming obligatory prayer (excludes sunrise) and remaining seconds.
     */
    fun nextPrayer(times: DailyPrayerTimes, nowMillis: Long = System.currentTimeMillis()): Pair<PrayerTimeSlot, Long> {
        val cal = Calendar.getInstance(CAIRO_TZ).apply { timeInMillis = nowMillis }
        val nowSeconds = cal.get(Calendar.HOUR_OF_DAY) * 3600L +
            cal.get(Calendar.MINUTE) * 60L +
            cal.get(Calendar.SECOND)

        val obligatory = times.slots.filter { it.key != "sunrise" }
        val upcoming = obligatory.firstOrNull { it.minutesFromMidnight * 60L > nowSeconds }
        return if (upcoming != null) {
            upcoming to (upcoming.minutesFromMidnight * 60L - nowSeconds)
        } else {
            val fajr = obligatory.first()
            val secsUntilTomorrowFajr = (24 * 3600L - nowSeconds) + fajr.minutesFromMidnight * 60L
            fajr to secsUntilTomorrowFajr
        }
    }

    fun formatCountdown(totalSeconds: Long): String {
        val clamped = totalSeconds.coerceAtLeast(0L)
        val hours = clamped / 3600L
        val minutes = (clamped % 3600L) / 60L
        val seconds = clamped % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    /**
     * Great-circle initial bearing from the city's coordinates to the Kaaba (degrees clockwise from North).
     */
    fun qiblaBearingDegrees(latDeg: Double, lonDeg: Double): Double {
        val lat1 = Math.toRadians(latDeg)
        val lon1 = Math.toRadians(lonDeg)
        val lat2 = Math.toRadians(KAABA_LAT)
        val lon2 = Math.toRadians(KAABA_LON)
        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val deg = Math.toDegrees(atan2(y, x))
        return (deg + 360.0) % 360.0
    }

    fun distanceToKaabaKm(latDeg: Double, lonDeg: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latDeg)
        val dLon = Math.toRadians(KAABA_LON - lonDeg)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latDeg)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return (r * c).roundToInt()
    }

    fun parseNetworkTimeToSlot(key: String, nameAr: String, raw: String): PrayerTimeSlot {
        // AlAdhan returns strings like "05:14 (EET)"
        val clean = raw.substringBefore(" ").trim()
        val parts = clean.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val mins = h * 60 + m
        return PrayerTimeSlot(
            key = key,
            nameAr = nameAr,
            time24 = String.format(Locale.US, "%02d:%02d", h, m),
            timeDisplayAr = formatTime12Arabic(h, m),
            minutesFromMidnight = mins
        )
    }

    data class HijriDate(val year: Int, val month: Int, val day: Int) {
        fun monthNameAr(): String = HIJRI_MONTHS.getOrElse(month - 1) { "" }
        fun formatArabic(): String = "$day ${monthNameAr()} $year هـ"
    }

    private val HIJRI_MONTHS = listOf(
        "محرّم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    fun currentHijriDate(nowMillis: Long = System.currentTimeMillis()): HijriDate {
        val cal = Calendar.getInstance(CAIRO_TZ).apply { timeInMillis = nowMillis }
        return gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /**
     * Kuwaity/astronomical civil conversion from Gregorian to Hijri date.
     * Note: actual Eid/Ramadan sightings follow Dar Al-Ifta Al-Misriyyah moon sighting.
     */
    fun gregorianToHijri(year: Int, month: Int, day: Int): HijriDate {
        val jd = floor(julianDate(year, month, day) + 0.5).toInt()
        var l = jd - 1948440 + 10632
        val n = ((l - 1) / 10631)
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val m = (24 * l) / 709
        val d = l - (709 * m) / 24
        val y = 30 * n + j - 30
        return HijriDate(year = y, month = m, day = d)
    }

    fun daysUntilHijriDate(targetMonth: Int, targetDay: Int, nowMillis: Long = System.currentTimeMillis()): Int {
        val current = currentHijriDate(nowMillis)
        val curDoy = (current.month - 1) * 29.5 + current.day
        val tarDoy = (targetMonth - 1) * 29.5 + targetDay
        val diff = tarDoy - curDoy
        return if (diff >= 0) diff.roundToInt() else (diff + 354.36).roundToInt()
    }

    data class GregorianDate(val year: Int, val month: Int, val day: Int) {
        fun formatArabic(): String = "$day ${GREGORIAN_MONTHS_AR.getOrElse(month - 1) { "" }} $year م"
    }

    private val GREGORIAN_MONTHS_AR = listOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    val hijriMonthNamesAr: List<String> get() = HIJRI_MONTHS
    val gregorianMonthNamesAr: List<String> get() = GREGORIAN_MONTHS_AR

    /**
     * Civil tabular conversion from Hijri date to Gregorian date.
     * Note: Actual Islamic months begin by crescent sighting (Dar Al-Ifta).
     */
    fun hijriToGregorian(hYear: Int, hMonth: Int, hDay: Int): GregorianDate {
        val jd = ((11 * hYear + 3) / 30) + 354 * hYear + 30 * hMonth -
            ((hMonth - 1) / 2) + hDay + 1948440 - 385
        var l = jd + 68569
        val n = (4 * l) / 146097
        l -= (146097 * n + 3) / 4
        val i = (4000 * (l + 1)) / 1461001
        l = l - (1461 * i) / 4 + 31
        val j = (80 * l) / 2447
        val d = l - (2447 * j) / 80
        l = j / 11
        val m = j + 2 - 12 * l
        val y = 100 * (n - 49) + i + l
        return GregorianDate(y, m, d)
    }

    data class CalendarDayEntry(
        val gregorianDay: Int,
        val gregorianMonth: Int,
        val gregorianYear: Int,
        val hijri: HijriDate,
        val isToday: Boolean
    )

    fun buildGregorianMonthCalendar(year: Int, month1Based: Int, nowMillis: Long = System.currentTimeMillis()): List<CalendarDayEntry> {
        val todayCal = Calendar.getInstance(CAIRO_TZ).apply { timeInMillis = nowMillis }
        val cal = Calendar.getInstance(CAIRO_TZ).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { d ->
            val h = gregorianToHijri(year, month1Based, d)
            val isToday = todayCal.get(Calendar.YEAR) == year &&
                (todayCal.get(Calendar.MONTH) + 1) == month1Based &&
                todayCal.get(Calendar.DAY_OF_MONTH) == d
            CalendarDayEntry(d, month1Based, year, h, isToday)
        }
    }

    data class RamadanDaySchedule(
        val ramadanDay: Int,
        val gregorianLabel: String,
        val imsakDisplayAr: String,
        val fajrDisplayAr: String,
        val maghribDisplayAr: String
    )

    /** Generates an authentic 30-day Ramadan schedule for the selected Egyptian city (Imsak = Fajr - 10m). */
    fun buildRamadanSchedule(city: EgyptCity, hijriYear: Int): List<RamadanDaySchedule> {
        return (1..30).map { rDay ->
            val g = hijriToGregorian(hijriYear, 9, rDay)
            val cal = Calendar.getInstance(CAIRO_TZ).apply {
                set(Calendar.YEAR, g.year)
                set(Calendar.MONTH, g.month - 1)
                set(Calendar.DAY_OF_MONTH, g.day)
                set(Calendar.HOUR_OF_DAY, 12)
            }
            val times = calculateLocal(city, cal.timeInMillis)
            val fajr = times.slots.first { it.key == "fajr" }
            val maghrib = times.slots.first { it.key == "maghrib" }
            val imsakMins = (fajr.minutesFromMidnight - 10 + 1440) % 1440
            RamadanDaySchedule(
                ramadanDay = rDay,
                gregorianLabel = "${g.day}/${g.month}",
                imsakDisplayAr = formatTime12Arabic(imsakMins / 60, imsakMins % 60),
                fajrDisplayAr = fajr.timeDisplayAr,
                maghribDisplayAr = maghrib.timeDisplayAr
            )
        }
    }

    private fun toSlot(key: String, nameAr: String, fractionalHour: Double): PrayerTimeSlot {
        val wrapped = fixHour(fractionalHour)
        val totalMinutes = (wrapped * 60.0).roundToInt() % (24 * 60)
        val h = totalMinutes / 60
        val m = totalMinutes % 60
        return PrayerTimeSlot(
            key = key,
            nameAr = nameAr,
            time24 = String.format(Locale.US, "%02d:%02d", h, m),
            timeDisplayAr = formatTime12Arabic(h, m),
            minutesFromMidnight = totalMinutes
        )
    }

    private fun formatTime12Arabic(hour24: Int, minute: Int): String {
        val suffix = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, suffix)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqt = q / 15.0 - fixHour(ra)
        return decl to eqt
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val cosH = (numerator / denominator).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(cosH)) / 15.0
    }

    private fun asrOffsetHours(lat: Double, decl: Double, shadowFactor: Double): Double {
        val angle = -Math.toDegrees(atan(1.0 / (shadowFactor + tan(Math.toRadians(abs(lat - decl))))))
        return hourAngle(lat, decl, angle)
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))
    private fun asinDeg(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun fixAngle(deg: Double) = (deg - 360.0 * floor(deg / 360.0))
    private fun fixHour(hr: Double) = (hr - 24.0 * floor(hr / 24.0))
}
