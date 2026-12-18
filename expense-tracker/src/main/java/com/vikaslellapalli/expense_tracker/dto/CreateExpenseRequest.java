package com.vikaslellapalli.expense_tracker.dto;

import com.vikaslellapalli.expense_tracker.entity.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateExpenseRequest(
        Long payerId,
        String description,
        BigDecimal amount,
        ExpenseCategory category,
        LocalDate expenseDate,
        List<Long> participantIds
) {
}