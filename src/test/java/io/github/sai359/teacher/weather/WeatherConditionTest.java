package io.github.sai359.teacher.weather;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WeatherConditionTest {

    @ParameterizedTest
    @CsvSource({"0, CLEAR", "2, CLOUDY", "45, FOG", "53, DRIZZLE", "63, RAIN", "81, RAIN",
            "75, SNOW", "95, THUNDERSTORM", "42, UNKNOWN"})
    void mapsWmoCodes(int code, WeatherCondition expected) {
        assertThat(WeatherCondition.fromWmoCode(code)).isEqualTo(expected);
    }
}
