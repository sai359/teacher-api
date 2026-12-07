package io.github.sai359.teacher.welcome;

import io.github.sai359.teacher.weather.Weather;

/** What GET /v1/welcome returns. {@code weather} is null if the weather provider was unavailable. */
public record WelcomeResponse(
        String date,
        String localTime,
        String timezone,
        PartOfDay partOfDay,
        Weather weather,
        String summary) {}
