package io.github.sai359.teacher.welcome;

import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;

import io.github.sai359.teacher.weather.WeatherClient;

@Service
public class WelcomeService {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final Clock clock;
    private final WeatherClient weatherClient;
    private final SuggestionEngine suggestions;

    public WelcomeService(Clock clock, WeatherClient weatherClient, SuggestionEngine suggestions) {
        this.clock = clock;
        this.weatherClient = weatherClient;
        this.suggestions = suggestions;
    }

    public WelcomeResponse welcome(double latitude, double longitude, ZoneId zone) {
        var now = ZonedDateTime.now(clock.withZone(zone));
        var weather = weatherClient.current(latitude, longitude).orElse(null);
        var summary = suggestions.summarise(now.toLocalTime(), weather);
        return new WelcomeResponse(
                now.toLocalDate().toString(),
                now.format(TIME),
                zone.getId(),
                PartOfDay.of(now.toLocalTime()),
                weather,
                summary);
    }
}
