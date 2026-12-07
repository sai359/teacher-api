package io.github.sai359.teacher.weather;

/** Coarse weather groups, mapped from WMO weather codes used by Open-Meteo. */
public enum WeatherCondition {
    CLEAR("Clear"),
    CLOUDY("Cloudy"),
    FOG("Fog"),
    DRIZZLE("Drizzle"),
    RAIN("Rain"),
    SNOW("Snow"),
    THUNDERSTORM("Thunderstorm"),
    UNKNOWN("Unknown");

    private final String label;

    WeatherCondition(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public boolean isWet() {
        return this == DRIZZLE || this == RAIN || this == THUNDERSTORM;
    }

    /** See https://open-meteo.com/en/docs (WMO Weather interpretation codes). */
    public static WeatherCondition fromWmoCode(int code) {
        return switch (code) {
            case 0 -> CLEAR;
            case 1, 2, 3 -> CLOUDY;
            case 45, 48 -> FOG;
            case 51, 53, 55, 56, 57 -> DRIZZLE;
            case 61, 63, 65, 66, 67, 80, 81, 82 -> RAIN;
            case 71, 73, 75, 77, 85, 86 -> SNOW;
            case 95, 96, 99 -> THUNDERSTORM;
            default -> UNKNOWN;
        };
    }
}
