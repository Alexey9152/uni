package com.example.lab8temperature;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TemperatureConverterTest {

    private static final double DELTA = 1e-9;

    @Test
    public void fahrenheitToCelsius_knownPoints() {
        assertEquals(0.0, TemperatureConverter.fahrenheitToCelsius(32), DELTA);
        assertEquals(100.0, TemperatureConverter.fahrenheitToCelsius(212), DELTA);
        assertEquals(-40.0, TemperatureConverter.fahrenheitToCelsius(-40), DELTA);
        assertEquals(37.0, TemperatureConverter.fahrenheitToCelsius(98.6), 1e-6);
    }

    @Test
    public void celsiusToFahrenheit_knownPoints() {
        assertEquals(32.0, TemperatureConverter.celsiusToFahrenheit(0), DELTA);
        assertEquals(212.0, TemperatureConverter.celsiusToFahrenheit(100), DELTA);
        assertEquals(-40.0, TemperatureConverter.celsiusToFahrenheit(-40), DELTA);
        assertEquals(98.6, TemperatureConverter.celsiusToFahrenheit(37), 1e-6);
    }

    @Test
    public void conversionsAreInverse() {
        for (double f = -100; f <= 300; f += 12.5) {
            double roundTrip = TemperatureConverter.celsiusToFahrenheit(
                    TemperatureConverter.fahrenheitToCelsius(f));
            assertEquals(f, roundTrip, DELTA);
        }
    }

    @Test
    public void absoluteZero_isValidOnlyAtOrAboveLimit() {
        assertTrue(TemperatureConverter.isValidCelsius(-273.15));
        assertFalse(TemperatureConverter.isValidCelsius(-273.16));
        assertTrue(TemperatureConverter.isValidFahrenheit(-459.67));
        assertFalse(TemperatureConverter.isValidFahrenheit(-459.68));
    }

    @Test
    public void zeroAndNegativeTemperatures_areValid() {
        assertTrue(TemperatureConverter.isValidCelsius(0));
        assertTrue(TemperatureConverter.isValidCelsius(-50));
        assertTrue(TemperatureConverter.isValidFahrenheit(0));
        assertTrue(TemperatureConverter.isValidFahrenheit(-40));
    }

    @Test
    public void parseInput_acceptsDotAndComma() {
        assertEquals(12.5, TemperatureConverter.parseInput("12.5"), DELTA);
        assertEquals(12.5, TemperatureConverter.parseInput("12,5"), DELTA);
        assertEquals(-3.0, TemperatureConverter.parseInput(" -3 "), DELTA);
        assertEquals(0.0, TemperatureConverter.parseInput("0"), DELTA);
    }

    @Test
    public void parseInput_rejectsInvalidText() {
        assertNull(TemperatureConverter.parseInput(null));
        assertNull(TemperatureConverter.parseInput(""));
        assertNull(TemperatureConverter.parseInput("   "));
        assertNull(TemperatureConverter.parseInput("abc"));
        assertNull(TemperatureConverter.parseInput("12,5,3"));
        assertNull(TemperatureConverter.parseInput("NaN"));
        assertNull(TemperatureConverter.parseInput("Infinity"));
    }
}
