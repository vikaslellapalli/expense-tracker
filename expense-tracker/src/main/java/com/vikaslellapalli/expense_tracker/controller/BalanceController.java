package com.vikaslellapalli.expense_tracker.controller;

import com.vikaslellapalli.expense_tracker.service.BalanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/groups/{groupId}/balances")
public class BalanceController {
    private final BalanceService balanceService;

    public BalanceController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @GetMapping
    public Map<Long, BigDecimal> getBalances(@PathVariable Long groupId) {
        return balanceService.calculateNetBalances(groupId);
    }

}