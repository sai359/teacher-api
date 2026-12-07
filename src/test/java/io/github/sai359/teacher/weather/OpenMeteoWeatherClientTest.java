package io.github.sai359.teacher.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.queryParam;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.startsWith;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import io.github.sai359.teacher.weather.OpenMeteoWeatherClient.WeatherProperties;

class OpenMeteoWeatherClientTest {

    private MockRestServiceServer server;
    private OpenMeteoWeatherClient client;

    @BeforeEach
    void setUp() {
        var builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new OpenMeteoWeatherClient(builder, new WeatherProperties("https://api.open-meteo.com"));
    }

    @Test
    void parsesCurrentWeather() {
        server.expect(requestTo(startsWith("https://api.open-meteo.com/v1/forecast")))
                .andExpect(queryParam("latitude", "55.95"))
                .andRespond(withSuccess("""
                        {"current":{"time":"2026-12-07T13:45","temperature_2m":7.4,"apparent_temperature":3.9,
                         "precipitation":0.6,"weather_code":61,"is_day":1,"wind_speed_10m":21.3}}
                        """, MediaType.APPLICATION_JSON));

        var w = client.current(55.95, -3.19).orElseThrow();

        assertThat(w.condition()).isEqualTo(WeatherCondition.RAIN);
        assertThat(w.temperatureC()).isEqualTo(7.4);
        assertThat(w.feelsLikeC()).isEqualTo(3.9);
        assertThat(w.isDay()).isTrue();
        server.verify();
    }

    @Test
    void providerFailureReturnsEmptyInsteadOfThrowing() {
        server.expect(requestTo(startsWith("https://api.open-meteo.com/v1/forecast"))).andRespond(withServerError());

        assertThat(client.current(55.95, -3.19)).isEmpty();
    }
}
