package com.vikaslellapalli.expense_tracker.repository;

import com.vikaslellapalli.expense_tracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByExpenseGroup_IdOrderByExpenseDateDesc(Long groupId);
}