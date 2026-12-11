package io.github.sai359.teacher.investments;

/**
 * One implementation per {@link InvestmentType}. Spring finds every @Component that implements this,
 * and {@link InvestmentService} picks the right one by type (strategy pattern).
 *
 * Rules for implementations:
 *  - pure: no I/O, no database, no clock. Same input = same output. That makes them trivial to test.
 *  - money via BigDecimal and {@link Money} for rounding.
 */
public interface InvestmentCalculator {

    InvestmentType type();

    /** One line shown by GET /v1/investments/types. */
    String description();

    ProjectionResult project(ProjectionRequest request);
}
