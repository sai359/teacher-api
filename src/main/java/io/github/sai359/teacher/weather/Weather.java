package io.github.sai359.teacher.weather;

/** Current weather at a location, in the units the API returns to clients. */
public record Weather(
        double temperatureC,
        double feelsLikeC,
        WeatherCondition condition,
        String description,
        boolean isDay,
        double windKmh,
        double precipitationMm) {}
