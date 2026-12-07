package io.github.sai359.teacher.weather;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Open-Meteo: free, no API key. https://open-meteo.com */
@Component
public class OpenMeteoWeatherClient implements WeatherClient {

    private static final Logger log = LoggerFactory.getLogger(OpenMeteoWeatherClient.class);
    private static final String FIELDS =
            "temperature_2m,apparent_temperature,precipitation,weather_code,is_day,wind_speed_10m";

    private final RestClient http;

    public OpenMeteoWeatherClient(RestClient.Builder builder, WeatherProperties props) {
        // Timeouts come from spring.http.client.* in application.yml (applied to the shared builder).
        this.http = builder.baseUrl(props.baseUrl()).build();
    }

    @Override
    public Optional<Weather> current(double latitude, double longitude) {
        try {
            var body = http.get()
                    .uri(u -> u.path("/v1/forecast")
                            .queryParam("latitude", latitude)
                            .queryParam("longitude", longitude)
                            .queryParam("current", FIELDS)
                            .build())
                    .retrieve()
                    .body(ForecastResponse.class);
            if (body == null || body.current() == null) {
                return Optional.empty();
            }
            var c = body.current();
            var condition = WeatherCondition.fromWmoCode(c.weatherCode());
            return Optional.of(new Weather(
                    c.temperature(), c.apparentTemperature(), condition, condition.label(),
                    c.isDay() == 1, c.windSpeed(), c.precipitation()));
        } catch (RestClientException e) {
            // Weather is a nice-to-have: log and degrade instead of failing the request.
            log.warn("Open-Meteo request failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record ForecastResponse(Current current) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Current(
            @JsonProperty("temperature_2m") double temperature,
            @JsonProperty("apparent_temperature") double apparentTemperature,
            @JsonProperty("precipitation") double precipitation,
            @JsonProperty("weather_code") int weatherCode,
            @JsonProperty("is_day") int isDay,
            @JsonProperty("wind_speed_10m") double windSpeed) {}

    @ConfigurationProperties("teacher.weather")
    public record WeatherProperties(String baseUrl) {}
}
