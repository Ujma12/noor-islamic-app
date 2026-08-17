package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.*

data class CityLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
)

data class PrayerTimings(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val fajrDate: Date,
    val sunriseDate: Date,
    val dhuhrDate: Date,
    val asrDate: Date,
    val maghribDate: Date,
    val ishaDate: Date,
    val nextPrayerName: String,
    val nextPrayerTimeFormatted: String,
    val timeRemainingMillis: Long,
    val currentPrayerName: String,
    val progressToNextPrayer: Float,
    val qiblaDirectionDeg: Double
)

object PrayerTimeCalculator {

    val popularCities = listOf(
        CityLocation("Mecca", "Saudi Arabia", 21.4225, 39.8262, 3.0),
        CityLocation("Medina", "Saudi Arabia", 24.5247, 39.5692, 3.0),
        CityLocation("Istanbul", "Turkey", 41.0082, 28.9784, 3.0),
        CityLocation("Cairo", "Egypt", 30.0444, 31.2357, 2.0),
        CityLocation("Dubai", "UAE", 25.2048, 55.2708, 4.0),
        CityLocation("London", "United Kingdom", 51.5074, -0.1278, 1.0),
        CityLocation("New York", "USA", 40.7128, -74.0060, -4.0),
        CityLocation("Jakarta", "Indonesia", -6.2088, 106.8456, 7.0),
        CityLocation("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, 8.0),
        CityLocation("Karachi", "Pakistan", 24.8607, 67.0011, 5.0),
        CityLocation("Toronto", "Canada", 43.6532, -79.3832, -4.0),
        CityLocation("Paris", "France", 48.8566, 2.3522, 2.0),
        CityLocation("Sydney", "Australia", -33.8688, 151.2093, 10.0),
        CityLocation("Tokyo", "Japan", 35.6762, 139.6503, 9.0)
    )

    // Kaaba Coordinates
    private const val KAABA_LAT = 21.4225
    private const val KAABA_LNG = 39.8262

    fun calculateQibla(latitude: Double, longitude: Double): Double {
        val latRad = Math.toRadians(latitude)
        val lngRad = Math.toRadians(longitude)
        val kaabaLatRad = Math.toRadians(KAABA_LAT)
        val kaabaLngRad = Math.toRadians(KAABA_LNG)

        val deltaLng = kaabaLngRad - lngRad
        val y = sin(deltaLng)
        val x = cos(latRad) * tan(kaabaLatRad) - sin(latRad) * cos(deltaLng)
        var qiblaRad = atan2(y, x)
        var qiblaDeg = Math.toDegrees(qiblaRad)
        if (qiblaDeg < 0) qiblaDeg += 360.0
        return qiblaDeg
    }

    fun calculatePrayerTimes(
        city: CityLocation,
        date: Date = Date(),
        fajrAngle: Double = 18.0,
        ishaAngle: Double = 17.0
    ): PrayerTimings {
        val calendar = Calendar.getInstance()
        calendar.time = date
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        // Solar Declination & Equation of Time approximations
        val d = (dayOfYear - 1) * 360.0 / 365.0
        val dRad = Math.toRadians(d)
        val declination = Math.toRadians(
            23.45 * sin(Math.toRadians(360.0 / 365.0 * (dayOfYear - 81)))
        )
        val eqTimeMinutes = 9.87 * sin(2 * dRad) - 7.53 * cos(dRad) - 1.5 * sin(dRad)

        val latRad = Math.toRadians(city.latitude)
        val timeZone = city.timezoneOffsetHours

        // Solar Noon in local standard hours
        val noonLocal = 12.0 + (timeZone - city.longitude / 15.0) - (eqTimeMinutes / 60.0)

        fun hourAngle(altitudeAngleDeg: Double): Double {
            val altRad = Math.toRadians(altitudeAngleDeg)
            val cosH = (sin(altRad) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))
            val clamped = cosH.coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(clamped)) / 15.0
        }

        val sunriseH = hourAngle(-0.833)
        val fajrH = hourAngle(-fajrAngle)
        val ishaH = hourAngle(-ishaAngle)

        // Asr (Shafi/Standard: shadow = object + noon shadow)
        val noonAltRad = Math.PI / 2.0 - abs(latRad - declination)
        val asrAltRad = atan(1.0 / (1.0 + tan(Math.PI / 2.0 - noonAltRad)))
        val asrH = Math.toDegrees(
            acos(((sin(asrAltRad) - sin(latRad) * sin(declination)) / (cos(latRad) * cos(declination))).coerceIn(-1.0, 1.0))
        ) / 15.0

        val fajrDec = noonLocal - fajrH
        val sunriseDec = noonLocal - sunriseH
        val dhuhrDec = noonLocal
        val asrDec = noonLocal + asrH
        val maghribDec = noonLocal + sunriseH
        val ishaDec = noonLocal + ishaH

        fun toDate(decHours: Double): Date {
            val cal = Calendar.getInstance()
            cal.time = date
            var h = decHours.toInt()
            var m = ((decHours - h) * 60.0).roundToInt()
            if (m >= 60) {
                h += 1
                m -= 60
            }
            if (h < 0) h += 24
            if (h >= 24) h %= 24
            cal.set(Calendar.HOUR_OF_DAY, h)
            cal.set(Calendar.MINUTE, m)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.time
        }

        val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        val fajrDate = toDate(fajrDec)
        val sunriseDate = toDate(sunriseDec)
        val dhuhrDate = toDate(dhuhrDec)
        val asrDate = toDate(asrDec)
        val maghribDate = toDate(maghribDec)
        val ishaDate = toDate(ishaDec)

        val now = Date()
        val nowMs = now.time

        data class PrayerSlot(val name: String, val start: Date, val end: Date)
        val slots = listOf(
            PrayerSlot("Fajr", fajrDate, sunriseDate),
            PrayerSlot("Sunrise", sunriseDate, dhuhrDate),
            PrayerSlot("Dhuhr", dhuhrDate, asrDate),
            PrayerSlot("Asr", asrDate, maghribDate),
            PrayerSlot("Maghrib", maghribDate, ishaDate),
            PrayerSlot("Isha", ishaDate, Date(fajrDate.time + 24 * 3600 * 1000L))
        )

        var currentName = "Isha"
        var nextName = "Fajr"
        var nextDate = Date(fajrDate.time + 24 * 3600 * 1000L)
        var currentSlotStart = ishaDate
        var currentSlotEnd = nextDate

        if (nowMs < fajrDate.time) {
            currentName = "Qiyam / Night"
            nextName = "Fajr"
            nextDate = fajrDate
            currentSlotStart = Date(ishaDate.time - 24 * 3600 * 1000L)
            currentSlotEnd = fajrDate
        } else {
            for (i in 0 until slots.size - 1) {
                if (nowMs >= slots[i].start.time && nowMs < slots[i + 1].start.time) {
                    currentName = slots[i].name
                    nextName = slots[i + 1].name
                    nextDate = slots[i + 1].start
                    currentSlotStart = slots[i].start
                    currentSlotEnd = slots[i + 1].start
                    break
                }
            }
        }

        val remainingMs = (nextDate.time - nowMs).coerceAtLeast(0L)
        val totalSlotMs = (currentSlotEnd.time - currentSlotStart.time).coerceAtLeast(1L)
        val elapsedMs = (nowMs - currentSlotStart.time).coerceAtLeast(0L)
        val progress = (elapsedMs.toFloat() / totalSlotMs.toFloat()).coerceIn(0f, 1f)

        return PrayerTimings(
            fajr = timeFormat.format(fajrDate),
            sunrise = timeFormat.format(sunriseDate),
            dhuhr = timeFormat.format(dhuhrDate),
            asr = timeFormat.format(asrDate),
            maghrib = timeFormat.format(maghribDate),
            isha = timeFormat.format(ishaDate),
            fajrDate = fajrDate,
            sunriseDate = sunriseDate,
            dhuhrDate = dhuhrDate,
            asrDate = asrDate,
            maghribDate = maghribDate,
            ishaDate = ishaDate,
            nextPrayerName = nextName,
            nextPrayerTimeFormatted = timeFormat.format(nextDate),
            timeRemainingMillis = remainingMs,
            currentPrayerName = currentName,
            progressToNextPrayer = progress,
            qiblaDirectionDeg = calculateQibla(city.latitude, city.longitude)
        )
    }

    fun formatDurationRemaining(millis: Long): String {
        val totalSecs = millis / 1000
        val hours = totalSecs / 3600
        val mins = (totalSecs % 3600) / 60
        val secs = totalSecs % 60
        return if (hours > 0) {
            String.format(Locale.getDefault(), "%dh %02dm", hours, mins)
        } else {
            String.format(Locale.getDefault(), "%02dm %02ds", mins, secs)
        }
    }
}
