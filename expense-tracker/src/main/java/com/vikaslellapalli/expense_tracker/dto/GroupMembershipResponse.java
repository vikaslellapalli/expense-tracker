package com.vikaslellapalli.expense_tracker.dto;

import java.time.LocalDateTime;

public record GroupMembershipResponse(
        Long membershipId,
        Long userId,
        Long groupId,
        LocalDateTime joinedAt
) {
}