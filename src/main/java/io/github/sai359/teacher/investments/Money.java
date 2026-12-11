package io.github.sai359.teacher.investments;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** Shared money helpers so every calculator rounds the same way. */
public final class Money {

    /** Precision for intermediate maths (don't round mid-calculation). */
    public static final MathContext MC = MathContext.DECIMAL64;

    private Money() {}

    /** Round for display: 2 decimal places, banker's rounding. Call this only on final values. */
    public static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_EVEN);
    }

    /** 5.5 -> 0.055 */
    public static BigDecimal percentToRate(BigDecimal percent) {
        return percent.divide(BigDecimal.valueOf(100), MC);
    }
}
