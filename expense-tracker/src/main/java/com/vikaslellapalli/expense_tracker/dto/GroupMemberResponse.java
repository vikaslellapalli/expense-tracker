package com.vikaslellapalli.expense_tracker.dto;

import java.time.LocalDateTime;

public record GroupMemberResponse(
        Long userId,
        String name,
        String email,
        LocalDateTime joinedAt
) {
}