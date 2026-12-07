package io.github.sai359.teacher.welcome;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import io.github.sai359.teacher.weather.Weather;
import io.github.sai359.teacher.weather.WeatherClient;
import io.github.sai359.teacher.weather.WeatherCondition;

@SpringBootTest
@AutoConfigureMockMvc
class WelcomeControllerTest {

    /** 7 Dec 2026, 13:45 UTC = 13:45 in Edinburgh (GMT in winter). */
    @TestConfiguration
    static class FixedClock {
        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(Instant.parse("2026-12-07T13:45:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired MockMvc mvc;
    @MockitoBean WeatherClient weather;

    @Test
    void returnsTimeWeatherAndSummary() throws Exception {
        given(weather.current(anyDouble(), anyDouble())).willReturn(Optional.of(
                new Weather(7.4, 3.9, WeatherCondition.RAIN, "Rain", true, 21.3, 0.6)));

        mvc.perform(get("/v1/welcome").param("lat", "55.95").param("lon", "-3.19").param("tz", "Europe/London"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-12-07"))
                .andExpect(jsonPath("$.localTime").value("13:45"))
                .andExpect(jsonPath("$.partOfDay").value("MIDDAY"))
                .andExpect(jsonPath("$.weather.condition").value("RAIN"))
                .andExpect(jsonPath("$.summary").value(org.hamcrest.Matchers.containsString("hot snacks")));
    }

    @Test
    void stillAnswersWhenWeatherIsDown() throws Exception {
        given(weather.current(anyDouble(), anyDouble())).willReturn(Optional.empty());

        mvc.perform(get("/v1/welcome"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weather").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.summary").isNotEmpty());
    }

    @Test
    void convertsToTheCallersTimezone() throws Exception {
        given(weather.current(anyDouble(), anyDouble())).willReturn(Optional.empty());

        mvc.perform(get("/v1/welcome").param("tz", "Asia/Kolkata"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.localTime").value("19:15"));
    }

    @Test
    void rejectsBadTimezone() throws Exception {
        mvc.perform(get("/v1/welcome").param("tz", "Mars/Olympus"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid timezone"));
    }

    @Test
    void rejectsOutOfRangeLatitude() throws Exception {
        mvc.perform(get("/v1/welcome").param("lat", "123"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void allowsTheTeacherWebsiteViaCors() throws Exception {
        given(weather.current(anyDouble(), anyDouble())).willReturn(Optional.empty());

        mvc.perform(get("/v1/welcome").header("Origin", "https://sai359.github.io"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://sai359.github.io"));
    }
}
