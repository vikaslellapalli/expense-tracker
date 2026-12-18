package com.vikaslellapalli.expense_tracker.repository;

import com.vikaslellapalli.expense_tracker.entity.GroupMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GroupMembershipRepository extends JpaRepository<GroupMembership, Long> {
    List<GroupMembership> findByExpenseGroup_Id(Long groupId);
    boolean existsByUser_IdAndExpenseGroup_Id(Long userId, Long groupId);
}
