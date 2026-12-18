package com.vikaslellapalli.expense_tracker.dto;

import java.time.LocalDateTime;

public record GroupResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdAt
) {
}