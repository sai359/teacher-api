package io.github.sai359.teacher.investments.calculators;

import org.springframework.stereotype.Component;

import io.github.sai359.teacher.common.NotImplementedYetException;
import io.github.sai359.teacher.investments.InvestmentCalculator;
import io.github.sai359.teacher.investments.InvestmentType;
import io.github.sai359.teacher.investments.ProjectionRequest;
import io.github.sai359.teacher.investments.ProjectionResult;

@Component
public class FixedDepositCalculator implements InvestmentCalculator {

    @Override
    public InvestmentType type() {
        return InvestmentType.FIXED_DEPOSIT;
    }

    @Override
    public String description() {
        return "A fixed amount at a fixed rate for a fixed term.";
    }

    @Override
    public ProjectionResult project(ProjectionRequest req) {
        // TODO(you): write the calculation.
        //  - Inputs: req.initialAmount(), req.monthlyContribution(), req.annualRatePercent(),
        //            req.years(), req.compoundsPerYear(), req.currency()
        //  - Use Money.percentToRate(...) and Money.MC for maths; Money.round(...) only on final values.
        //  - Build one YearRow per year, then return a ProjectionResult.
        //  - Make the tests in FixedDepositCalculatorTest pass (remove @Disabled there first).
        throw new NotImplementedYetException("FixedDeposit projection");
    }
}
