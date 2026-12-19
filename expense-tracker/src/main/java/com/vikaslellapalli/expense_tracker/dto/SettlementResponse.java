package com.vikaslellapalli.expense_tracker.dto;

import java.math.BigDecimal;

public record SettlementResponse(
        Long fromUserId,
        Long toUserId,
        BigDecimal amount
) {
}