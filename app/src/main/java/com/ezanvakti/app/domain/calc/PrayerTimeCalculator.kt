package com.ezanvakti.app.domain.calc

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.TimeZone
import kotlin.math.*

enum class CalculationMethod(
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null,
    val imsakOffsetMinutes: Int = 0
) {
    DIYANET("Diyanet İşleri Başkanlığı", 18.0, 17.0, null, 0),
    MWL("Dünya İslam Birliği (MWL)", 18.0, 17.0),
    ISNA("Kuzey Amerika (ISNA)", 15.0, 15.0),
    UMM_AL_QURA("Ümmü'l-Kura (Mekke)", 18.5, 0.0, 90),
    EGYPT("Mısır Genel Kurumu", 19.5, 17.5),
    KARACHI("Karaçi Üniversitesi", 18.0, 18.0)
}

enum class AsrMadhhab(val displayName: String, val shadowFactor: Double) {
    STANDARD("Şâfiî / Mâlikî / Hanbelî (Standart)", 1.0),
    HANAFI("Hanefî", 2.0)
}

data class DailyPrayerTimes(
    val date: LocalDate,
    val imsak: LocalTime,
    val gunes: LocalTime,
    val ogle: LocalTime,
    val ikindi: LocalTime,
    val aksam: LocalTime,
    val yatsi: LocalTime,
    val source: String,
    val updatedAtMillis: Long
) {
    fun asOrderedList(): List<Pair<String, LocalTime>> = listOf(
        "İmsak" to imsak,
        "Güneş" to gunes,
        "Öğle" to ogle,
        "İkindi" to ikindi,
        "Akşam" to aksam,
        "Yatsı" to yatsi
    )
}

object PrayerTimeCalculator {

    fun calculate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod = CalculationMethod.DIYANET,
        madhhab: AsrMadhhab = AsrMadhhab.STANDARD,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DailyPrayerTimes {
        val tzOffsetHours = TimeZone.getTimeZone(zoneId).getOffset(
            date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        ) / 3600000.0

        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd)

        val dhuhrHours = 12.0 + tzOffsetHours - longitude / 15.0 - eqTime / 60.0

        val sunriseAngle = 0.8333
        val sunriseDiff = hourAngle(latitude, decl, -sunriseAngle)
        val gunesHours = dhuhrHours - sunriseDiff
        val aksamHours = dhuhrHours + sunriseDiff

        val fajrDiff = hourAngle(latitude, decl, -method.fajrAngle)
        val imsakHours = dhuhrHours - fajrDiff - (method.imsakOffsetMinutes / 60.0)

        val asrTargetAngle = Math.toDegrees(
            atan(1.0 / (madhhab.shadowFactor + tan(Math.toRadians(abs(latitude - decl)))))
        )
        val asrDiff = hourAngle(latitude, decl, asrTargetAngle)
        val ikindiHours = dhuhrHours + asrDiff

        val yatsiHours = if (method.ishaMinutesAfterMaghrib != null) {
            aksamHours + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            val ishaDiff = hourAngle(latitude, decl, -method.ishaAngle)
            dhuhrHours + ishaDiff
        }

        // Diyanet temkin payları (yaklaşık astronomik düzeltme)
        val ogleAdjusted = dhuhrHours + (5.0 / 60.0)
        val aksamAdjusted = aksamHours + (if (method == CalculationMethod.DIYANET) 7.0 / 60.0 else 0.0)

        return DailyPrayerTimes(
            date = date,
            imsak = hoursToLocalTime(imsakHours),
            gunes = hoursToLocalTime(gunesHours),
            ogle = hoursToLocalTime(ogleAdjusted),
            ikindi = hoursToLocalTime(ikindiHours),
            aksam = hoursToLocalTime(aksamAdjusted),
            yatsi = hoursToLocalTime(yatsiHours),
            source = "Çevrimdışı Astronomik Hesap (${method.displayName})",
            updatedAtMillis = System.currentTimeMillis()
        )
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
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))

        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(
            atan2(
                cos(Math.toRadians(e)) * sin(Math.toRadians(l)),
                cos(Math.toRadians(l))
            )
        ) / 15.0
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        val eqTime = (q / 15.0 - fixHour(ra)) * 60.0
        return decl to eqTime
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val cosVal = (sin(Math.toRadians(angle)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(decl))) /
            (cos(Math.toRadians(lat)) * cos(Math.toRadians(decl)))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped)) / 15.0
    }

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h % 24.0
        if (res < 0) res += 24.0
        return res
    }

    private fun hoursToLocalTime(hours: Double): LocalTime {
        val normalized = fixHour(hours)
        val totalMinutes = (normalized * 60.0).roundToInt().coerceIn(0, 1439)
        return LocalTime.of(totalMinutes / 60, totalMinutes % 60)
    }
}
