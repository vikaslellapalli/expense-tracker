package com.vikaslellapalli.expense_tracker.repository;

import com.vikaslellapalli.expense_tracker.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseSplitRepository
        extends JpaRepository<ExpenseSplit, Long> {

    List<ExpenseSplit> findByExpense_Id(Long expenseId);
    List<ExpenseSplit> findByExpense_ExpenseGroup_Id(Long groupId);
}