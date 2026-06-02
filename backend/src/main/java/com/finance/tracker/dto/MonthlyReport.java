package com.finance.tracker.dto;

import com.finance.tracker.model.Transaction;

import java.math.BigDecimal;
import java.util.List;

public record MonthlyReport(
        int year,
        int month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netSavings,
        List<CategoryTotal> incomeByCategory,
        List<CategoryTotal> expenseByCategory,
        List<BudgetAlert> budgetAlerts,
        List<Transaction> transactions
) {
}
