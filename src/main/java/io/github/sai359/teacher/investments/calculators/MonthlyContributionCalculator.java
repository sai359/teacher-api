package io.github.sai359.teacher.investments.calculators;

import org.springframework.stereotype.Component;

import io.github.sai359.teacher.common.NotImplementedYetException;
import io.github.sai359.teacher.investments.InvestmentCalculator;
import io.github.sai359.teacher.investments.InvestmentType;
import io.github.sai359.teacher.investments.ProjectionRequest;
import io.github.sai359.teacher.investments.ProjectionResult;

@Component
public class MonthlyContributionCalculator implements InvestmentCalculator {

    @Override
    public InvestmentType type() {
        return InvestmentType.MONTHLY_CONTRIBUTION;
    }

    @Override
    public String description() {
        return "A starting amount plus a fixed amount added every month.";
    }

    @Override
    public ProjectionResult project(ProjectionRequest req) {
        // TODO(you): write the calculation.
        //  - Inputs: req.initialAmount(), req.monthlyContribution(), req.annualRatePercent(),
        //            req.years(), req.compoundsPerYear(), req.currency()
        //  - Use Money.percentToRate(...) and Money.MC for maths; Money.round(...) only on final values.
        //  - Build one YearRow per year, then return a ProjectionResult.
        //  - Make the tests in MonthlyContributionCalculatorTest pass (remove @Disabled there first).
        throw new NotImplementedYetException("MonthlyContribution projection");
    }
}
