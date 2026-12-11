package io.github.sai359.teacher.investments;

/**
 * The kinds of investment Teacher can project.
 * To add a new one: add a constant here, then create a class in calculators/ that implements
 * {@link InvestmentCalculator} and returns this constant from type(). Nothing else needs changing.
 */
public enum InvestmentType {
    LUMP_SUM,              // one-off amount left to grow
    MONTHLY_CONTRIBUTION,  // regular monthly saving (SIP-style)
    FIXED_DEPOSIT          // fixed rate, fixed term
    // TODO(you): add more, e.g. STOCKS_AND_SHARES_ISA, PENSION, BONDS ...
}
