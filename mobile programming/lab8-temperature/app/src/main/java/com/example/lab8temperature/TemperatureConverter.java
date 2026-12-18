package com.example.lab8temperature;

public final class TemperatureConverter {

    public static final double ABSOLUTE_ZERO_CELSIUS = -273.15;
    public static final double ABSOLUTE_ZERO_FAHRENHEIT = -459.67;

    private TemperatureConverter() {
    }

    public static double fahrenheitToCelsius(double fahrenheit) {
        return (fahrenheit - 32) * 5 / 9;
    }

    public static double celsiusToFahrenheit(double celsius) {
        return celsius * 9 / 5 + 32;
    }

    public static boolean isValidCelsius(double celsius) {
        return celsius >= ABSOLUTE_ZERO_CELSIUS;
    }

    public static boolean isValidFahrenheit(double fahrenheit) {
        return fahrenheit >= ABSOLUTE_ZERO_FAHRENHEIT;
    }

    /**
     * Разбирает ввод пользователя. Принимает запятую и точку как разделитель.
     * Возвращает null, если строка пустая, не число, NaN или бесконечность.
     */
    public static Double parseInput(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.trim().replace(',', '.');
        if (normalized.isEmpty()) {
            return null;
        }
        try {
            double value = Double.parseDouble(normalized);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
