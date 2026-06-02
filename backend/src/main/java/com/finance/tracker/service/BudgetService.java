package com.finance.tracker.service;

import com.finance.tracker.model.Budget;
import com.finance.tracker.repository.BudgetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BudgetService {
    private final BudgetRepository budgetRepository;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    public List<Budget> findAll() {
        return budgetRepository.findAll();
    }

    public List<Budget> findMonthly(int year, int month) {
        return budgetRepository.findByYearAndMonth(year, month);
    }

    public Budget save(Budget budget) {
        budget.setCategory(budget.getCategory().trim());
        budgetRepository.findByCategoryIgnoreCaseAndYearAndMonth(
                budget.getCategory(), budget.getYear(), budget.getMonth()
        ).ifPresent(existing -> budget.setId(existing.getId()));
        return budgetRepository.save(budget);
    }

    public void delete(Long id) {
        budgetRepository.deleteById(id);
    }
}
