package com.vikaslellapalli.expense_tracker.controller;

import com.vikaslellapalli.expense_tracker.dto.SettlementResponse;
import com.vikaslellapalli.expense_tracker.service.BalanceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groups/{groupId}/settlements")
public class SettlementController {

    private final BalanceService balanceService;

    public SettlementController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @GetMapping
    public List<SettlementResponse> getSettlements(
            @PathVariable Long groupId) {
        return balanceService.simplifyDebts(groupId);
    }
}