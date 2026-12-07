package io.github.sai359.teacher.welcome;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

import io.github.sai359.teacher.weather.Weather;
import io.github.sai359.teacher.weather.WeatherCondition;

/**
 * Turns time of day + weather into a short, casual line for the welcome screen.
 * Pure and deterministic (no I/O), so it's easy to unit-test. Later this can be swapped for an AI call.
 */
@Component
public class SuggestionEngine {

    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm", Locale.UK);

    public String summarise(LocalTime time, Weather weather) {
        var part = PartOfDay.of(time);
        var clock = time.format(HH_MM);

        if (weather == null) {
            return "%s. It's %s. %s".formatted(part.greeting(), clock, suggestionWithoutWeather(part));
        }
        var situation = "%s. It's %s, %s and %s°C (feels like %s°C)."
                .formatted(part.greeting(), clock, describe(weather.condition()),
                        round(weather.temperatureC()), round(weather.feelsLikeC()));
        return situation + " " + suggestion(part, weather);
    }

    String suggestion(PartOfDay part, Weather w) {
        var c = w.condition();
        double feels = w.feelsLikeC();

        if (part == PartOfDay.NIGHT) {
            return "It's late. Write a few lines about today, then get some sleep.";
        }
        if (c == WeatherCondition.THUNDERSTORM) {
            return "Stormy outside, so stay in. Good time for a focused task and a hot drink.";
        }
        if (c == WeatherCondition.SNOW) {
            return "Snow out there. Wrap up warm if you go out, or stay in with something hot.";
        }
        if (c.isWet()) {
            return switch (part) {
                case EARLY_MORNING, MORNING -> "Take an umbrella if you head out, and start with your most important task.";
                case MIDDAY, AFTERNOON -> "Rainy afternoon. Grab some hot snacks and get one solid task done indoors.";
                case EVENING -> "Wet evening. Stay in, have something warm, and journal about your day.";
                case NIGHT -> "It's late. Write a few lines about today, then get some sleep.";
            };
        }
        if (feels < 3) {
            return "Properly cold. A hot drink first, and wear layers if you go out.";
        }
        if (feels >= 26) {
            return "Hot today. Drink water and keep heavy work for the cooler hours.";
        }
        if ((c == WeatherCondition.CLEAR || c == WeatherCondition.CLOUDY) && w.isDay() && feels >= 10) {
            return "Nice weather. A 20-minute walk outside would do you good.";
        }
        return switch (part) {
            case EARLY_MORNING -> "Early start. Plan your top 3 tasks before anything else.";
            case MORNING -> "Fresh morning. Pick your top 3 tasks for today.";
            case MIDDAY -> "Midday. Have a proper lunch, then check how your top tasks are going.";
            case AFTERNOON -> "Afternoon slump time. A short break, then finish one task completely.";
            case EVENING -> "Evening. Wind down and write about how today went.";
            case NIGHT -> "It's late. Write a few lines about today, then get some sleep.";
        };
    }

    private String suggestionWithoutWeather(PartOfDay part) {
        return switch (part) {
            case EARLY_MORNING, MORNING -> "Pick your top 3 tasks for today.";
            case MIDDAY, AFTERNOON -> "Check in on your top tasks and take a short break.";
            case EVENING -> "Wind down and write about how today went.";
            case NIGHT -> "It's late. Write a few lines about today, then get some sleep.";
        };
    }

    private static String describe(WeatherCondition c) {
        return switch (c) {
            case CLEAR -> "clear skies";
            case CLOUDY -> "cloudy";
            case FOG -> "foggy";
            case DRIZZLE -> "drizzling";
            case RAIN -> "raining";
            case SNOW -> "snowing";
            case THUNDERSTORM -> "stormy";
            case UNKNOWN -> "unsettled";
        };
    }

    private static long round(double v) {
        return Math.round(v);
    }
}
