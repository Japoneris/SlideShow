package com.example.slideshow.data

import kotlin.math.roundToInt

enum class WeatherUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F")
}

/** Pure Celsius-to-display conversions; Open-Meteo always returns Celsius. */
object WeatherTemperature {
    fun convert(celsius: Double, unit: WeatherUnit): Double =
        if (unit == WeatherUnit.FAHRENHEIT) celsius * 9.0 / 5.0 + 32.0 else celsius

    fun format(celsius: Double, unit: WeatherUnit): String =
        "${convert(celsius, unit).roundToInt()}${unit.symbol}"

    fun formatRange(minCelsius: Double, maxCelsius: Double, unit: WeatherUnit): String =
        "${format(minCelsius, unit)} / ${format(maxCelsius, unit)}"
}
