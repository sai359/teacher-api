package io.github.sai359.teacher.weather;

import java.util.Optional;

/** Port for fetching weather; the app depends on this, not on a specific provider. */
public interface WeatherClient {

    /** Current weather, or empty if the provider is unavailable. Never throws for provider errors. */
    Optional<Weather> current(double latitude, double longitude);
}
