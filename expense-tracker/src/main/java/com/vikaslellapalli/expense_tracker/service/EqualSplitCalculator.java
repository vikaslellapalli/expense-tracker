package com.vikaslellapalli.expense_tracker.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class EqualSplitCalculator {

    public List<BigDecimal> calculateShares(BigDecimal total, int participantCount) {
        if (total == null || total.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (total.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount cannot have more than two decimal places");
        }

        if (participantCount <= 0) {
            throw new IllegalArgumentException(
                    "There must be at least one participant");
        }

        long totalCents = total.movePointRight(2).longValueExact();
        long centsPerPerson = totalCents/participantCount;
        long leftOverCents = totalCents%participantCount;

        List<BigDecimal> shares = new ArrayList<>();

        for(int i=0;i<participantCount;i++){
            long shareCents = centsPerPerson+(i<leftOverCents ? 1 : 0);
            shares.add(BigDecimal.valueOf(shareCents, 2));
        }

        return shares;
    }
}
