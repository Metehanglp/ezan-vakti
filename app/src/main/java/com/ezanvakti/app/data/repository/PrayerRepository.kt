package com.ezanvakti.app.data.repository

import com.ezanvakti.app.data.local.*
import com.ezanvakti.app.data.remote.ApiService
import com.ezanvakti.app.domain.calc.AsrMadhhab
import com.ezanvakti.app.domain.calc.CalculationMethod
import com.ezanvakti.app.domain.calc.DailyPrayerTimes
import com.ezanvakti.app.domain.calc.PrayerTimeCalculator
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

class PrayerRepository(
    private val dao: PrayerTimesDao,
    private val api: ApiService
) {
    fun observeSavedCities(): Flow<List<SavedCityEntity>> = dao.observeSavedCities()

    suspend fun saveCity(city: CityOption) {
        dao.saveCity(
            SavedCityEntity(
                cityKey = "${city.cityName}-${city.districtName}",
                cityName = city.cityName,
                districtName = city.districtName,
                latitude = city.latitude,
                longitude = city.longitude
            )
        )
    }

    suspend fun deleteCity(city: SavedCityEntity) {
        dao.deleteCity(city)
    }

    suspend fun getPrayerTimesForDate(
        cityKey: String,
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        madhhab: AsrMadhhab,
        forceRefresh: Boolean = false
    ): DailyPrayerTimes {
        val dateIso = date.toString()
        if (!forceRefresh) {
            dao.getForDate(cityKey, dateIso)?.let { return it.toDomain() }
        }
        return try {
            val monthTimes = api.fetchMonthlyPrayerTimes(
                year = date.year,
                month = date.monthValue,
                latitude = latitude,
                longitude = longitude,
                method = method,
                madhhab = madhhab
            )
            dao.insertAll(monthTimes.map { it.toEntity(cityKey) })
            monthTimes.firstOrNull { it.date == date }
                ?: PrayerTimeCalculator.calculate(date, latitude, longitude, method, madhhab)
        } catch (_: Exception) {
            dao.getForDate(cityKey, dateIso)?.toDomain()
                ?: PrayerTimeCalculator.calculate(date, latitude, longitude, method, madhhab)
        }
    }

    suspend fun getPrayerTimesRange(
        cityKey: String,
        startDate: LocalDate,
        daysCount: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        madhhab: AsrMadhhab
    ): List<DailyPrayerTimes> {
        val endDate = startDate.plusDays((daysCount - 1).toLong())
        val cached = dao.getRange(cityKey, startDate.toString(), endDate.toString())
        if (cached.size >= daysCount) {
            return cached.map { it.toDomain() }
        }
        // Try fetching online for the month(s), fallback to offline astronomical calculation
        try {
            val month1 = api.fetchMonthlyPrayerTimes(startDate.year, startDate.monthValue, latitude, longitude, method, madhhab)
            dao.insertAll(month1.map { it.toEntity(cityKey) })
            if (endDate.monthValue != startDate.monthValue) {
                val month2 = api.fetchMonthlyPrayerTimes(endDate.year, endDate.monthValue, latitude, longitude, method, madhhab)
                dao.insertAll(month2.map { it.toEntity(cityKey) })
            }
        } catch (_: Exception) {
            // Offline mode: use astronomical calculation
        }

        val updatedCache = dao.getRange(cityKey, startDate.toString(), endDate.toString())
            .associateBy { it.dateIso }

        return (0 until daysCount).map { offset ->
            val d = startDate.plusDays(offset.toLong())
            updatedCache[d.toString()]?.toDomain()
                ?: PrayerTimeCalculator.calculate(d, latitude, longitude, method, madhhab)
        }
    }

    private fun PrayerTimesCacheEntity.toDomain() = DailyPrayerTimes(
        date = LocalDate.parse(dateIso),
        imsak = LocalTime.parse(imsak),
        gunes = LocalTime.parse(gunes),
        ogle = LocalTime.parse(ogle),
        ikindi = LocalTime.parse(ikindi),
        aksam = LocalTime.parse(aksam),
        yatsi = LocalTime.parse(yatsi),
        source = source,
        updatedAtMillis = updatedAtMillis
    )

    private fun DailyPrayerTimes.toEntity(cityKey: String) = PrayerTimesCacheEntity(
        cityKey = cityKey,
        dateIso = date.toString(),
        imsak = imsak.toString(),
        gunes = gunes.toString(),
        ogle = ogle.toString(),
        ikindi = ikindi.toString(),
        aksam = aksam.toString(),
        yatsi = yatsi.toString(),
        source = source,
        updatedAtMillis = updatedAtMillis
    )
}
