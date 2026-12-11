package io.github.sai359.teacher.investments.calculators;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import io.github.sai359.teacher.investments.InvestmentType;
import io.github.sai359.teacher.investments.ProjectionRequest;

/**
 * Write these BEFORE the calculator (TDD): work one example out by hand or in a spreadsheet,
 * put the expected numbers here, then make the code match.
 */
class MonthlyContributionCalculatorTest {

    private final MonthlyContributionCalculator calculator = new MonthlyContributionCalculator();

    private static ProjectionRequest request(String initial, String monthly, String ratePercent, int years) {
        return new ProjectionRequest(InvestmentType.MONTHLY_CONTRIBUTION, new BigDecimal(initial), new BigDecimal(monthly),
                new BigDecimal(ratePercent), years, 12, "GBP");
    }

    @Test
    void reportsItsType() {
        assertThat(calculator.type()).isEqualTo(InvestmentType.MONTHLY_CONTRIBUTION);
    }

    @Test
    @Disabled("TODO(you): fill in expected values, remove @Disabled, then implement project()")
    void projectsAKnownExample() {
        var result = calculator.project(request("1000", "0", "5", 10));

        assertThat(result.yearly()).hasSize(10);
        assertThat(result.finalValue()).isEqualByComparingTo("0.00");      // TODO(you): expected value
        assertThat(result.totalContributed()).isEqualByComparingTo("0.00"); // TODO(you)
        assertThat(result.finalValue())
                .isEqualByComparingTo(result.totalContributed().add(result.totalGrowth()));
    }

    @Test
    @Disabled("TODO(you)")
    void zeroRateMeansNoGrowth() {
        var result = calculator.project(request("1000", "0", "0", 5));
        assertThat(result.totalGrowth()).isEqualByComparingTo("0");
    }

    // TODO(you): more cases: negative rate, 1 year, 60 years, yearly vs monthly compounding ...
}
