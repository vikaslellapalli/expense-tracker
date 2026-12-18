package com.vikaslellapalli.expense_tracker.controller;

import com.vikaslellapalli.expense_tracker.dto.CreateExpenseRequest;
import com.vikaslellapalli.expense_tracker.dto.ExpenseResponse;
import com.vikaslellapalli.expense_tracker.entity.Expense;
import com.vikaslellapalli.expense_tracker.service.ExpenseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(
            @PathVariable Long groupId,
            @RequestBody CreateExpenseRequest request) {

        Expense expense = expenseService.createExpense(
                groupId,
                request.payerId(),
                request.description(),
                request.amount(),
                request.category(),
                request.expenseDate(),
                request.participantIds()
        );

        ExpenseResponse response = new ExpenseResponse(
                expense.getId(),
                groupId,
                request.payerId(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getExpenseDate()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<ExpenseResponse> getGroupExpenses(@PathVariable Long groupId) {
        return expenseService.getGroupExpenses(groupId)
                .stream()
                .map(expense -> new ExpenseResponse(
                        expense.getId(),
                        groupId,
                        expense.getPaidBy().getId(),
                        expense.getDescription(),
                        expense.getAmount(),
                        expense.getCategory(),
                        expense.getExpenseDate()
                ))
                .toList();
    }
}