package com.finance.tracker.repository;

import com.finance.tracker.model.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findByYearAndMonth(int year, int month);

    Optional<Budget> findByCategoryIgnoreCaseAndYearAndMonth(String category, int year, int month);
}
