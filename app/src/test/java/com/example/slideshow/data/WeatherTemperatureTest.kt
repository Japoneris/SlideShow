package com.example.slideshow.data

import org.junit.Assert.assertEquals
import org.junit.Test

class WeatherTemperatureTest {
    @Test
    fun celsiusIsUnchangedAndFahrenheitConvertsCorrectly() {
        assertEquals(20.0, WeatherTemperature.convert(20.0, WeatherUnit.CELSIUS), 0.0001)
        assertEquals(32.0, WeatherTemperature.convert(0.0, WeatherUnit.FAHRENHEIT), 0.0001)
        assertEquals(68.0, WeatherTemperature.convert(20.0, WeatherUnit.FAHRENHEIT), 0.0001)
        assertEquals(212.0, WeatherTemperature.convert(100.0, WeatherUnit.FAHRENHEIT), 0.0001)
        assertEquals(-40.0, WeatherTemperature.convert(-40.0, WeatherUnit.FAHRENHEIT), 0.0001)
    }

    @Test
    fun formatUsesTheSelectedUnitSymbolAndRoundsToWholeDegrees() {
        assertEquals("20°C", WeatherTemperature.format(20.4, WeatherUnit.CELSIUS))
        assertEquals("68°F", WeatherTemperature.format(20.0, WeatherUnit.FAHRENHEIT))
        assertEquals("54°F", WeatherTemperature.format(12.1, WeatherUnit.FAHRENHEIT))
    }

    @Test
    fun formatRangeAppliesTheSelectedUnitToBothBounds() {
        assertEquals("5°C / 14°C", WeatherTemperature.formatRange(5.2, 13.8, WeatherUnit.CELSIUS))
        assertEquals("41°F / 57°F", WeatherTemperature.formatRange(5.0, 14.0, WeatherUnit.FAHRENHEIT))
    }
}
