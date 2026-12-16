package com.ezanvakti.app.data.repository

import com.ezanvakti.app.data.remote.ApiService
import com.ezanvakti.app.data.remote.MosquePlace
import com.ezanvakti.app.data.remote.WeatherInfo

class WeatherAndPlacesRepository(private val api: ApiService) {
    private var lastWeather: Pair<String, WeatherInfo>? = null

    suspend fun getWeather(cityKey: String, lat: Double, lon: Double, forceRefresh: Boolean = false): Result<WeatherInfo> {
        if (!forceRefresh) {
            lastWeather?.let { (key, info) ->
                if (key == cityKey) return Result.success(info)
            }
        }
        return try {
            val info = api.fetchWeather(lat, lon)
            lastWeather = cityKey to info
            Result.success(info)
        } catch (e: Exception) {
            lastWeather?.second?.let { Result.success(it) } ?: Result.failure(e)
        }
    }

    suspend fun getNearbyMosques(lat: Double, lon: Double): Result<List<MosquePlace>> {
        return try {
            Result.success(api.fetchNearbyMosques(lat, lon))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
