package com.example.agrismart.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

data class Forecast(
    val day: String,
    val temp: String,
    val humidity: String,
    val condition: String,
    val tempValue: Double
)

data class WeatherUiState(
    val isLoading: Boolean = false,
    val city: String = "",
    val temperature: String = "",
    val humidity: String = "",
    val wind: String = "",
    val description: String = "",
    val icon: String = "",
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val advice: String = "",
    val forecast: List<Forecast> = emptyList(),
    val error: String? = null
)

class WeatherViewModel : ViewModel() {

    private val apiKey = "74d4d9334e6b60d4ae2f80b82eaac198"

    private val _weatherState = MutableStateFlow(WeatherUiState())
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    // 🌱 SAFE AI LOGIC
    private fun generateAdvice(temp: Double, humidity: Int, wind: Double, condition: String): String {
        return when {
            condition.contains("rain", true) ->
                "🌧 Rain expected → delay irrigation"

            temp > 30 && humidity < 50 ->
                "🔥 Hot & dry → increase irrigation + mulch"

            humidity > 85 ->
                "⚠ High humidity → fungal risk"

            wind > 10 ->
                "🌬 Windy → avoid spraying"

            temp < 10 ->
                "🥶 Cold → protect crops"

            else ->
                "🌱 Good farming conditions"
        }
    }

    fun fetchWeatherByCity(city: String) {

        _weatherState.value = _weatherState.value.copy(
            isLoading = true,
            error = null,
            city = city
        )

        viewModelScope.launch {

            try {
                val response = withContext(Dispatchers.IO) {
                    URL(
                        "https://api.openweathermap.org/data/2.5/forecast?q=$city&units=metric&appid=$apiKey"
                    ).readText()
                }

                parseWeather(response)

            } catch (e: Exception) {
                _weatherState.value = _weatherState.value.copy(
                    isLoading = false,
                    error = "Failed to load weather ❌"
                )
            }
        }
    }

    fun fetchWeatherByLocation(lat: Double, lon: Double) {

        viewModelScope.launch {

            try {
                val response = withContext(Dispatchers.IO) {
                    URL(
                        "https://api.openweathermap.org/data/2.5/forecast?lat=$lat&lon=$lon&units=metric&appid=$apiKey"
                    ).readText()
                }

                parseWeather(response, lat, lon)

            } catch (e: Exception) {
                _weatherState.value = _weatherState.value.copy(
                    isLoading = false,
                    error = "Location weather failed ❌"
                )
            }
        }
    }

    // 🌦 SAFE PARSER (NO CRASHES)
    private fun parseWeather(response: String, lat: Double = 0.0, lon: Double = 0.0) {

        try {
            val json = JSONObject(response)
            val list = json.optJSONArray("list")

            if (list == null || list.length() == 0) {
                _weatherState.value = _weatherState.value.copy(
                    isLoading = false,
                    error = "No weather data found"
                )
                return
            }

            val first = list.optJSONObject(0) ?: JSONObject()

            val main = first.optJSONObject("main") ?: JSONObject()
            val windObj = first.optJSONObject("wind") ?: JSONObject()
            val weatherArray = first.optJSONArray("weather")

            val weather = weatherArray?.optJSONObject(0) ?: JSONObject()

            val temp = main.optDouble("temp", 0.0)
            val humidity = main.optInt("humidity", 0)
            val windSpeed = windObj.optDouble("speed", 0.0)

            val icon = weather.optString("icon", "01d")
            val desc = weather.optString("description", "Unknown")
            val condition = weather.optString("main", "Clear")

            val forecastList = mutableListOf<Forecast>()

            for (i in 0 until list.length() step 8) {
                val item = list.optJSONObject(i) ?: continue
                val m = item.optJSONObject("main") ?: continue
                val wArr = item.optJSONArray("weather")

                val w = wArr?.optJSONObject(0)

                val t = m.optDouble("temp", 0.0)
                val h = m.optInt("humidity", 0)
                val c = w?.optString("main") ?: "N/A"

                val dt = item.optLong("dt", 0)

                val day = try {
                    SimpleDateFormat("EEE, dd MMM", Locale.getDefault())
                        .format(Date(dt * 1000))
                } catch (e: Exception) {
                    "Unknown"
                }

                forecastList.add(
                    Forecast(
                        day = day,
                        temp = "$t°C",
                        humidity = "$h%",
                        condition = c,
                        tempValue = t
                    )
                )
            }

            _weatherState.value = WeatherUiState(
                isLoading = false,
                city = _weatherState.value.city,
                temperature = "$temp°C",
                humidity = "$humidity%",
                wind = "$windSpeed m/s",
                description = desc,
                icon = icon,
                lat = lat,
                lon = lon,
                advice = generateAdvice(temp, humidity, windSpeed, condition),
                forecast = forecastList,
                error = null
            )

        } catch (e: Exception) {
            _weatherState.value = _weatherState.value.copy(
                isLoading = false,
                error = "Parsing error"
            )
        }
    }
}