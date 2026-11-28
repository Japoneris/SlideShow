package com.example.slideshow.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class WeatherInfo(
    val currentTemp: Double,
    val currentConditionCode: Int,
    val forecast: List<ForecastDay>
)

data class ForecastDay(
    val date: String,
    val maxTemp: Double,
    val minTemp: Double,
    val conditionCode: Int
)

object WeatherService {
    private const val TAG = "WeatherService"

    suspend fun fetchWeather(lat: Double, lon: Double): WeatherInfo? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val urlString = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current_weather=true&daily=temperature_2m_max,temperature_2m_min,weathercode&timezone=auto"
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode == 200) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)
                
                // Parse current weather
                val currentJSON = json.getJSONObject("current_weather")
                val currentTemp = currentJSON.getDouble("temperature")
                val currentCode = currentJSON.getInt("weathercode")

                // Parse forecast
                val dailyJSON = json.getJSONObject("daily")
                val times = dailyJSON.getJSONArray("time")
                val maxTemps = dailyJSON.getJSONArray("temperature_2m_max")
                val minTemps = dailyJSON.getJSONArray("temperature_2m_min")
                val codes = dailyJSON.getJSONArray("weathercode")

                val forecastList = mutableListOf<ForecastDay>()
                val length = minOf(times.length(), 5) // Show up to 5 days of forecast
                for (i in 0 until length) {
                    forecastList.add(
                        ForecastDay(
                            date = times.getString(i),
                            maxTemp = maxTemps.getDouble(i),
                            minTemp = minTemps.getDouble(i),
                            conditionCode = codes.getInt(i)
                        )
                    )
                }

                WeatherInfo(currentTemp, currentCode, forecastList)
            } else {
                Log.e(TAG, "Error fetching weather: ${connection.responseCode}")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during weather fetch", e)
            null
        } finally {
            connection?.disconnect()
        }
    }

    fun getWeatherDescription(code: Int): String {
        return when (code) {
            0 -> "Clear sky ☀️"
            1, 2, 3 -> "Partly cloudy 🌤️"
            45, 48 -> "Foggy 🌫️"
            51, 53, 55 -> "Drizzle 🌧️"
            56, 57 -> "Freezing drizzle 🌨️"
            61, 63, 65 -> "Rainy 🌧️"
            66, 67 -> "Freezing rain 🌨️"
            71, 73, 75 -> "Snowy ❄️"
            77 -> "Snow grains ❄️"
            80, 81, 82 -> "Rain showers 🌦️"
            85, 86 -> "Snow showers 🌨️"
            95 -> "Thunderstorm ⛈️"
            96, 99 -> "Thunderstorm with hail ⛈️"
            else -> "Unknown weather ❓"
        }
    }
}
