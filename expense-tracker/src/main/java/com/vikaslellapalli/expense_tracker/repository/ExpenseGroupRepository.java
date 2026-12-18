package com.vikaslellapalli.expense_tracker.repository;

import com.vikaslellapalli.expense_tracker.entity.ExpenseGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseGroupRepository
        extends JpaRepository<ExpenseGroup, Long> {
}
