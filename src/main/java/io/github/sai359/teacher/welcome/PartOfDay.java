package io.github.sai359.teacher.welcome;

import java.time.LocalTime;

public enum PartOfDay {
    EARLY_MORNING("Good morning"),
    MORNING("Good morning"),
    MIDDAY("Good afternoon"),
    AFTERNOON("Good afternoon"),
    EVENING("Good evening"),
    NIGHT("Hi");

    private final String greeting;

    PartOfDay(String greeting) {
        this.greeting = greeting;
    }

    public String greeting() {
        return greeting;
    }

    public static PartOfDay of(LocalTime t) {
        int h = t.getHour();
        if (h >= 5 && h < 8) return EARLY_MORNING;
        if (h >= 8 && h < 12) return MORNING;
        if (h >= 12 && h < 14) return MIDDAY;
        if (h >= 14 && h < 17) return AFTERNOON;
        if (h >= 17 && h < 22) return EVENING;
        return NIGHT;
    }
}
