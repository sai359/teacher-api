package io.github.sai359.teacher.welcome;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import io.github.sai359.teacher.weather.Weather;
import io.github.sai359.teacher.weather.WeatherCondition;

class SuggestionEngineTest {

    private final SuggestionEngine engine = new SuggestionEngine();

    private static Weather weather(WeatherCondition c, double feels, boolean day) {
        return new Weather(feels + 2, feels, c, c.label(), day, 10, 0);
    }

    @Test
    void rainyMiddaySuggestsHotSnacks() {
        var s = engine.summarise(LocalTime.of(13, 15), weather(WeatherCondition.RAIN, 6, true));
        assertThat(s)
                .startsWith("Good afternoon. It's 13:15, raining and 8°C (feels like 6°C).")
                .contains("hot snacks");
    }

    @Test
    void lateNightAlwaysSaysWindDown() {
        var s = engine.summarise(LocalTime.of(23, 40), weather(WeatherCondition.CLEAR, 15, false));
        assertThat(s).contains("get some sleep");
    }

    @Test
    void niceDaySuggestsAWalk() {
        var s = engine.summarise(LocalTime.of(10, 0), weather(WeatherCondition.CLEAR, 16, true));
        assertThat(s).contains("walk outside");
    }

    @Test
    void freezingSaysHotDrink() {
        var s = engine.summarise(LocalTime.of(9, 0), weather(WeatherCondition.CLOUDY, -2, true));
        assertThat(s).contains("hot drink");
    }

    @Test
    void worksWithoutWeather() {
        var s = engine.summarise(LocalTime.of(18, 30), null);
        assertThat(s).isEqualTo("Good evening. It's 18:30. Wind down and write about how today went.");
    }

    @ParameterizedTest
    @CsvSource({
            "05:00, EARLY_MORNING", "07:59, EARLY_MORNING", "08:00, MORNING", "11:59, MORNING",
            "12:00, MIDDAY", "13:59, MIDDAY", "14:00, AFTERNOON", "17:00, EVENING",
            "21:59, EVENING", "22:00, NIGHT", "00:30, NIGHT", "04:59, NIGHT"})
    void partOfDayBoundaries(LocalTime time, PartOfDay expected) {
        assertThat(PartOfDay.of(time)).isEqualTo(expected);
    }
}
