package io.github.sai359.teacher.investments;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Body of POST /v1/investments/projections.
 * Money is BigDecimal, never double: 0.1 + 0.2 != 0.3 in floating point.
 *
 * @param type                which calculator to use
 * @param initialAmount       amount invested at the start (can be 0)
 * @param monthlyContribution amount added every month (can be 0)
 * @param annualRatePercent   expected yearly return, e.g. 5.5 for 5.5%
 * @param years               how long to project
 * @param compoundsPerYear    how often interest compounds (12 = monthly, 1 = yearly); optional
 * @param currency            ISO code, defaults to GBP
 */
public record ProjectionRequest(
        @NotNull InvestmentType type,
        @NotNull @DecimalMin("0") @DecimalMax("100000000") BigDecimal initialAmount,
        @DecimalMin("0") @DecimalMax("1000000") BigDecimal monthlyContribution,
        @NotNull @DecimalMin("-100") @DecimalMax("100") BigDecimal annualRatePercent,
        @Min(1) @Max(60) int years,
        @Min(1) @Max(365) Integer compoundsPerYear,
        @Pattern(regexp = "[A-Z]{3}") String currency) {

    public ProjectionRequest {
        if (monthlyContribution == null) monthlyContribution = BigDecimal.ZERO;
        if (compoundsPerYear == null) compoundsPerYear = 12;
        if (currency == null) currency = "GBP";
    }
}
