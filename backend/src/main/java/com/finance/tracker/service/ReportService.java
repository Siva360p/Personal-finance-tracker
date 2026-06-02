package com.finance.tracker.service;

import com.finance.tracker.dto.BudgetAlert;
import com.finance.tracker.dto.CategoryTotal;
import com.finance.tracker.dto.MonthlyReport;
import com.finance.tracker.model.Budget;
import com.finance.tracker.model.Transaction;
import com.finance.tracker.model.TransactionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {
    private final TransactionService transactionService;
    private final BudgetService budgetService;

    public ReportService(TransactionService transactionService, BudgetService budgetService) {
        this.transactionService = transactionService;
        this.budgetService = budgetService;
    }

    public MonthlyReport monthlyReport(int year, int month) {
        List<Transaction> transactions = transactionService.findMonthly(year, month);
        List<Budget> budgets = budgetService.findMonthly(year, month);

        BigDecimal totalIncome = sumByType(transactions, TransactionType.INCOME);
        BigDecimal totalExpense = sumByType(transactions, TransactionType.EXPENSE);
        List<CategoryTotal> expenses = categoryTotals(transactions, TransactionType.EXPENSE);

        Map<String, BigDecimal> spentByCategory = expenses.stream()
                .collect(Collectors.toMap(
                        total -> total.category().toLowerCase(),
                        CategoryTotal::total
                ));

        List<BudgetAlert> alerts = budgets.stream()
                .map(budget -> buildAlert(budget, spentByCategory.getOrDefault(
                        budget.getCategory().toLowerCase(), BigDecimal.ZERO
                )))
                .sorted(Comparator.comparing(BudgetAlert::usagePercent).reversed())
                .toList();

        return new MonthlyReport(
                year,
                month,
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense),
                categoryTotals(transactions, TransactionType.INCOME),
                expenses,
                alerts,
                transactions
        );
    }

    private BigDecimal sumByType(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<CategoryTotal> categoryTotals(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .collect(Collectors.groupingBy(Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)))
                .entrySet()
                .stream()
                .map(entry -> new CategoryTotal(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CategoryTotal::total).reversed())
                .toList();
    }

    private BudgetAlert buildAlert(Budget budget, BigDecimal spent) {
        BigDecimal remaining = budget.getLimitAmount().subtract(spent);
        double usagePercent = BigDecimal.ZERO.compareTo(budget.getLimitAmount()) == 0
                ? 0
                : spent.multiply(BigDecimal.valueOf(100))
                .divide(budget.getLimitAmount(), 2, RoundingMode.HALF_UP)
                .doubleValue();

        return new BudgetAlert(
                budget.getCategory(),
                budget.getLimitAmount(),
                spent,
                remaining,
                usagePercent,
                spent.compareTo(budget.getLimitAmount()) > 0
        );
    }
}
