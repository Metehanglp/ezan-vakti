package com.ezanvakti.app.domain.calc

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthName: String
) {
    val formatted: String get() = "$day $monthName $year"
}

data class ReligiousDay(
    val name: String,
    val date: LocalDate,
    val hijriText: String,
    val description: String
)

object HijriCalendarHelper {

    private val hijriMonthsTr = listOf(
        "Muharrem", "Safer", "Rebiülevvel", "Rebiülahir",
        "Cemaziyelevvel", "Cemaziyelahir", "Recep", "Şaban",
        "Ramazan", "Şevval", "Zilkade", "Zilhicce"
    )

    fun toHijri(date: LocalDate): HijriDateInfo {
        val hDate = HijrahDate.from(date)
        val day = hDate.get(ChronoField.DAY_OF_MONTH)
        val month = hDate.get(ChronoField.MONTH_OF_YEAR)
        val year = hDate.get(ChronoField.YEAR_OF_ERA)
        return HijriDateInfo(
            day = day,
            month = month,
            year = year,
            monthName = hijriMonthsTr.getOrElse(month - 1) { "" }
        )
    }

    fun toGregorian(hijriYear: Int, hijriMonth: Int, hijriDay: Int): LocalDate? {
        return try {
            val hDate = HijrahDate.of(hijriYear, hijriMonth, hijriDay)
            LocalDate.from(hDate)
        } catch (_: Exception) {
            null
        }
    }

    fun getMonthNames(): List<String> = hijriMonthsTr

    fun getReligiousDays(): List<ReligiousDay> = listOf(
        ReligiousDay("Üç Ayların Başlangıcı", LocalDate.of(2026, 12, 10), "1 Recep 1448", "Recep, Şaban ve Ramazan aylarının başlangıcı."),
        ReligiousDay("Regaib Kandili", LocalDate.of(2026, 12, 10), "1 Recep 1448 (Perşembe Gecesi)", "Rahmet ve mağfiret gecesi."),
        ReligiousDay("Miraç Kandili", LocalDate.of(2027, 1, 5), "27 Recep 1448", "İsra ve Miraç mucizesinin anıldığı mübarek gece."),
        ReligiousDay("Berat Kandili", LocalDate.of(2027, 1, 23), "15 Şaban 1448", "Şaban ayının 15. gecesi, kurtuluş ve arınma gecesi."),
        ReligiousDay("Ramazan Başlangıcı", LocalDate.of(2027, 2, 8), "1 Ramazan 1448", "On bir ayın sultanı Ramazan-ı Şerif'in ilk günü."),
        ReligiousDay("Kadir Gecesi", LocalDate.of(2027, 3, 6), "27 Ramazan 1448", "Kur'an-ı Kerim'in indirilmeye başlandığı bin aydan hayırlı gece."),
        ReligiousDay("Ramazan Bayramı (1. Gün)", LocalDate.of(2027, 3, 10), "1 Şevval 1448", "Mübarek Ramazan Bayramı."),
        ReligiousDay("Kurban Bayramı (1. Gün)", LocalDate.of(2027, 5, 17), "10 Zilhicce 1448", "Mübarek Kurban Bayramı."),
        ReligiousDay("Hicri Yılbaşı", LocalDate.of(2027, 6, 6), "1 Muharrem 1449", "1449 Hicri yılının başlangıcı."),
        ReligiousDay("Aşure Günü", LocalDate.of(2027, 6, 15), "10 Muharrem 1449", "Muharrem ayının 10. günü."),
        ReligiousDay("Mevlid Kandili", LocalDate.of(2027, 8, 15), "12 Rebiülevvel 1449", "Peygamber Efendimiz Hz. Muhammed'in (s.a.v.) veladet gecesi.")
    )

    fun nextReligiousDay(today: LocalDate = LocalDate.now()): Pair<ReligiousDay, Long>? {
        val next = getReligiousDays()
            .filter { !it.date.isBefore(today) }
            .minByOrNull { it.date } ?: return null
        val daysLeft = ChronoUnit.DAYS.between(today, next.date)
        return next to daysLeft
    }
}
