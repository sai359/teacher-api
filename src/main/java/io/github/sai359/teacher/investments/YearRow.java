package io.github.sai359.teacher.investments;

import java.math.BigDecimal;

/** One row of the year-by-year breakdown. All values are cumulative at the END of that year. */
public record YearRow(
        int year,
        BigDecimal totalContributed,
        BigDecimal totalGrowth,
        BigDecimal balance) {}
