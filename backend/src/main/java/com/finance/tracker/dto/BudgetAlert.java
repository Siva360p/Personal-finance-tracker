package com.finance.tracker.dto;

import java.math.BigDecimal;

public record BudgetAlert(
        String category,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        double usagePercent,
        boolean exceeded
) {
}
