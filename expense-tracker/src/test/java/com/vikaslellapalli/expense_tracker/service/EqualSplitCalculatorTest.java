package com.vikaslellapalli.expense_tracker.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EqualSplitCalculatorTest {

    private final EqualSplitCalculator calculator =
            new EqualSplitCalculator();

    @Test
    void distributesLeftoverCentsAcrossShares() {
        List<BigDecimal> shares = calculator.calculateShares(
                new BigDecimal("10.00"),
                3
        );

        assertEquals(
                List.of(
                        new BigDecimal("3.34"),
                        new BigDecimal("3.33"),
                        new BigDecimal("3.33")
                ),
                shares
        );
    }
}