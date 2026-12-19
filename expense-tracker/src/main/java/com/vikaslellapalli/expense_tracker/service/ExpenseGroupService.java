package com.vikaslellapalli.expense_tracker.service;

import com.vikaslellapalli.expense_tracker.dto.GroupMemberResponse;
import com.vikaslellapalli.expense_tracker.entity.ExpenseGroup;
import com.vikaslellapalli.expense_tracker.entity.GroupMembership;
import com.vikaslellapalli.expense_tracker.entity.User;
import com.vikaslellapalli.expense_tracker.repository.ExpenseGroupRepository;
import com.vikaslellapalli.expense_tracker.repository.GroupMembershipRepository;
import com.vikaslellapalli.expense_tracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExpenseGroupService {
    private final ExpenseGroupRepository groupRepository;
    private final GroupMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public ExpenseGroupService(
            ExpenseGroupRepository groupRepository,
            GroupMembershipRepository membershipRepository,
            UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ExpenseGroup createGroup(String name, String description) {
        return groupRepository.save(new ExpenseGroup(name, description));
    }

    @Transactional
    public GroupMembership addMember(Long groupId, Long userId) {
        ExpenseGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (membershipRepository.existsByUser_IdAndExpenseGroup_Id(userId, groupId)) {
            throw new IllegalArgumentException("User is already a member of this group");
        }

        return membershipRepository.save(new GroupMembership(user, group));
    }

    @Transactional(readOnly = true)
    public List<ExpenseGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<GroupMemberResponse> getMembers(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new IllegalArgumentException("Group not found");
        }

        return membershipRepository.findByExpenseGroup_Id(groupId)
                .stream()
                .map(membership -> new GroupMemberResponse(
                        membership.getUser().getId(),
                        membership.getUser().getName(),
                        membership.getUser().getEmail(),
                        membership.getJoinedAt()
                ))
                .toList();
    }
}
