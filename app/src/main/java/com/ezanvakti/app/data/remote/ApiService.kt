package com.ezanvakti.app.data.remote

import com.ezanvakti.app.data.local.QuranVerseCacheEntity
import com.ezanvakti.app.domain.calc.AsrMadhhab
import com.ezanvakti.app.domain.calc.CalculationMethod
import com.ezanvakti.app.domain.calc.DailyPrayerTimes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

data class WeatherInfo(
    val temperatureC: Double,
    val apparentTempC: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val precipitationProbPercent: Int,
    val conditionText: String,
    val dailyForecast: List<DailyForecastItem>
)

data class DailyForecastItem(
    val dateIso: String,
    val minTemp: Double,
    val maxTemp: Double,
    val precipProb: Int,
    val conditionText: String
)

data class MosquePlace(
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double
)

data class RestaurantPlace(
    val name: String,
    val address: String,
    val phone: String,
    val latitude: Double,
    val longitude: Double,
    val distanceMeters: Double,
    val halalVerified: Boolean,
    val halalLabel: String
)

data class QuranAyahRemote(
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val turkishText: String,
    val juz: Int,
    val page: Int
)

class ApiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private suspend fun getJson(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "EzanVakti-Android/1.0")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Sunucu hatası: ${response.code}")
            }
            response.body?.string() ?: throw IllegalStateException("Boş yanıt")
        }
    }

    suspend fun fetchMonthlyPrayerTimes(
        year: Int,
        month: Int,
        latitude: Double,
        longitude: Double,
        method: CalculationMethod,
        madhhab: AsrMadhhab
    ): List<DailyPrayerTimes> {
        val methodCode = when (method) {
            CalculationMethod.DIYANET -> 13
            CalculationMethod.MWL -> 3
            CalculationMethod.ISNA -> 2
            CalculationMethod.UMM_AL_QURA -> 4
            CalculationMethod.EGYPT -> 5
            CalculationMethod.KARACHI -> 1
        }
        val school = if (madhhab == AsrMadhhab.HANAFI) 1 else 0
        val url = "https://api.aladhan.com/v1/calendar/$year/$month?latitude=$latitude&longitude=$longitude&method=$methodCode&school=$school"
        val body = getJson(url)
        val root = JSONObject(body)
        val dataArray = root.getJSONArray("data")
        val result = mutableListOf<DailyPrayerTimes>()
        val now = System.currentTimeMillis()

        for (i in 0 until dataArray.length()) {
            val dayObj = dataArray.getJSONObject(i)
            val timings = dayObj.getJSONObject("timings")
            val gregorian = dayObj.getJSONObject("date").getJSONObject("gregorian")
            val dateParts = gregorian.getString("date").split("-") // DD-MM-YYYY
            val date = LocalDate.of(dateParts[2].toInt(), dateParts[1].toInt(), dateParts[0].toInt())

            result.add(
                DailyPrayerTimes(
                    date = date,
                    imsak = parseAladhanTime(timings.getString("Fajr")),
                    gunes = parseAladhanTime(timings.getString("Sunrise")),
                    ogle = parseAladhanTime(timings.getString("Dhuhr")),
                    ikindi = parseAladhanTime(timings.getString("Asr")),
                    aksam = parseAladhanTime(timings.getString("Maghrib")),
                    yatsi = parseAladhanTime(timings.getString("Isha")),
                    source = if (method == CalculationMethod.DIYANET) "Diyanet İşleri (Aladhan API)" else method.displayName,
                    updatedAtMillis = now
                )
            )
        }
        return result
    }

    private fun parseAladhanTime(raw: String): LocalTime {
        val clean = raw.substringBefore(" ").trim()
        val parts = clean.split(":")
        return LocalTime.of(parts[0].toInt().coerceIn(0, 23), parts[1].toInt().coerceIn(0, 59))
    }

    suspend fun fetchSurahWithTranslation(
        surahNumber: Int,
        mealId: String
    ): List<QuranVerseCacheEntity> {
        val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,$mealId"
        val body = getJson(url)
        val root = JSONObject(body)
        val data = root.getJSONArray("data")
        val arabicAyahs = data.getJSONObject(0).getJSONArray("ayahs")
        val trAyahs = data.getJSONObject(1).getJSONArray("ayahs")

        val list = mutableListOf<QuranVerseCacheEntity>()
        for (i in 0 until arabicAyahs.length()) {
            val ar = arabicAyahs.getJSONObject(i)
            val tr = trAyahs.getJSONObject(i)
            list.add(
                QuranVerseCacheEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ar.getInt("numberInSurah"),
                    mealId = mealId,
                    arabicText = ar.getString("text"),
                    turkishText = tr.getString("text"),
                    juzNumber = ar.getInt("juz"),
                    pageNumber = ar.getInt("page")
                )
            )
        }
        return list
    }

    suspend fun fetchWeather(latitude: Double, longitude: Double): WeatherInfo {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation_probability,weather_code,wind_speed_10m" +
            "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,weather_code&timezone=auto&forecast_days=5"
        val body = getJson(url)
        val root = JSONObject(body)
        val current = root.getJSONObject("current")
        val daily = root.getJSONObject("daily")
        val dates = daily.getJSONArray("time")
        val mins = daily.getJSONArray("temperature_2m_min")
        val maxs = daily.getJSONArray("temperature_2m_max")
        val precips = daily.getJSONArray("precipitation_probability_max")
        val codes = daily.getJSONArray("weather_code")

        val forecasts = mutableListOf<DailyForecastItem>()
        for (i in 0 until dates.length()) {
            forecasts.add(
                DailyForecastItem(
                    dateIso = dates.getString(i),
                    minTemp = mins.getDouble(i),
                    maxTemp = maxs.getDouble(i),
                    precipProb = precips.optInt(i, 0),
                    conditionText = weatherCodeToTurkish(codes.getInt(i))
                )
            )
        }

        return WeatherInfo(
            temperatureC = current.getDouble("temperature_2m"),
            apparentTempC = current.getDouble("apparent_temperature"),
            humidityPercent = current.getInt("relative_humidity_2m"),
            windSpeedKmh = current.getDouble("wind_speed_10m"),
            precipitationProbPercent = current.optInt("precipitation_probability", 0),
            conditionText = weatherCodeToTurkish(current.getInt("weather_code")),
            dailyForecast = forecasts
        )
    }

    suspend fun fetchNearbyMosques(latitude: Double, longitude: Double, radiusMeters: Int = 4000): List<MosquePlace> {
        val query = "[out:json][timeout:12];(node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$radiusMeters,$latitude,$longitude);way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$radiusMeters,$latitude,$longitude););out center 25;"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://overpass-api.de/api/interpreter?data=$encoded"
        val body = getJson(url)
        val root = JSONObject(body)
        val elements = root.getJSONArray("elements")
        val mosques = mutableListOf<MosquePlace>()

        for (i in 0 until elements.length()) {
            val el = elements.getJSONObject(i)
            val tags = el.optJSONObject("tags") ?: continue
            val name = tags.optString("name", "Cami / Mescit")
            val lat = if (el.has("lat")) el.getDouble("lat") else el.optJSONObject("center")?.optDouble("lat") ?: continue
            val lon = if (el.has("lon")) el.getDouble("lon") else el.optJSONObject("center")?.optDouble("lon") ?: continue
            val street = tags.optString("addr:street", "")
            val district = tags.optString("addr:suburb", tags.optString("addr:district", ""))
            val address = listOf(street, district).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Konum koordinatları mevcut" }
            val dist = haversineMeters(latitude, longitude, lat, lon)
            mosques.add(MosquePlace(name, address, lat, lon, dist))
        }
        return mosques.sortedBy { it.distanceMeters }
    }

    suspend fun fetchNearbyRestaurants(latitude: Double, longitude: Double, radiusMeters: Int = 3500): List<RestaurantPlace> {
        val query = "[out:json][timeout:12];(node[\"amenity\"=\"restaurant\"][\"diet:halal\"](around:$radiusMeters,$latitude,$longitude);node[\"amenity\"=\"restaurant\"](around:$radiusMeters,$latitude,$longitude););out 25;"
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://overpass-api.de/api/interpreter?data=$encoded"
        val body = getJson(url)
        val root = JSONObject(body)
        val elements = root.getJSONArray("elements")
        val list = mutableListOf<RestaurantPlace>()

        for (i in 0 until elements.length()) {
            val el = elements.getJSONObject(i)
            val tags = el.optJSONObject("tags") ?: continue
            val name = tags.optString("name", ""); if (name.isBlank()) continue
            val lat = el.optDouble("lat", Double.NaN)
            val lon = el.optDouble("lon", Double.NaN)
            if (lat.isNaN() || lon.isNaN()) continue
            val street = tags.optString("addr:street", "")
            val district = tags.optString("addr:suburb", tags.optString("addr:district", ""))
            val address = listOf(street, district).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "Adres belirtilmemiş" }
            val phone = tags.optString("phone", tags.optString("contact:phone", ""))
            val halalTag = tags.optString("diet:halal", "").lowercase()
            val verified = halalTag == "yes" || halalTag == "only"
            val label = when (halalTag) {
                "only" -> "OSM Etiketi: Sadece Helal"
                "yes" -> "OSM Etiketi: Helal Seçenek Mevcut"
                else -> "Doğrulanmadı (İşletmeye Sorunuz)"
            }
            list.add(RestaurantPlace(name, address, phone, lat, lon, haversineMeters(latitude, longitude, lat, lon), verified, label))
        }
        return list.sortedWith(compareByDescending<RestaurantPlace> { it.halalVerified }.thenBy { it.distanceMeters })
    }

    private fun haversineMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
        val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return r * c
    }

    private fun weatherCodeToTurkish(code: Int): String = when (code) {
        0 -> "Açık ve Güneşli"
        1, 2 -> "Az Bulutlu"
        3 -> "Çok Bulutlu"
        45, 48 -> "Sisli"
        51, 53, 55 -> "Çisenti"
        61, 63, 65 -> "Yağmurlu"
        71, 73, 75 -> "Kar Yağışlı"
        80, 81, 82 -> "Sağanak Yağışlı"
        95, 96, 99 -> "Gök Gürültülü Sağanak"
        else -> "Parçalı Bulutlu"
    }
}
