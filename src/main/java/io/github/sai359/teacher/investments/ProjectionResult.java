package io.github.sai359.teacher.investments;

import java.math.BigDecimal;
import java.util.List;

/** What a calculator returns. finalValue = totalContributed + totalGrowth. */
public record ProjectionResult(
        InvestmentType type,
        String currency,
        BigDecimal totalContributed,
        BigDecimal totalGrowth,
        BigDecimal finalValue,
        List<YearRow> yearly,
        String note) {}
