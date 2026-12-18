package com.vikaslellapalli.expense_tracker.dto;

import com.vikaslellapalli.expense_tracker.entity.ExpenseCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        Long groupId,
        Long payerId,
        String description,
        BigDecimal amount,
        ExpenseCategory category,
        LocalDate expenseDate
) {
}