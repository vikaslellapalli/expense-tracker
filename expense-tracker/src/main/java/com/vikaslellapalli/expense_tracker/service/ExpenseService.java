package com.vikaslellapalli.expense_tracker.service;

import com.vikaslellapalli.expense_tracker.dto.GroupMemberResponse;
import com.vikaslellapalli.expense_tracker.entity.*;
import com.vikaslellapalli.expense_tracker.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository splitRepository;
    private final ExpenseGroupRepository groupRepository;
    private final GroupMembershipRepository membershipRepository;
    private final UserRepository userRepository;
    private final EqualSplitCalculator splitCalculator;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            ExpenseSplitRepository splitRepository,
            ExpenseGroupRepository groupRepository,
            GroupMembershipRepository membershipRepository,
            UserRepository userRepository,
            EqualSplitCalculator splitCalculator) {
        this.expenseRepository = expenseRepository;
        this.splitRepository = splitRepository;
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
        this.splitCalculator = splitCalculator;
    }

    @Transactional
    public Expense createExpense(
            Long groupId,
            Long payerId,
            String description,
            BigDecimal amount,
            ExpenseCategory category,
            LocalDate expenseDate,
            List<Long> participantIds) {

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }

        if (category == null || expenseDate == null) {
            throw new IllegalArgumentException(
                    "Category and expense date are required");
        }

        if (participantIds == null || participantIds.isEmpty()
                || participantIds.contains(null)) {
            throw new IllegalArgumentException(
                    "At least one participant is required");
        }

        List<Long> sortedParticipantsIds = participantIds.stream().distinct().sorted().toList();

        if(sortedParticipantsIds.size() != participantIds.size()){
            throw new IllegalArgumentException(
                    "A participant cannot be listed more than once");
        }

        ExpenseGroup group = groupRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        User payer = userRepository.findById(payerId)
                .orElseThrow(() -> new IllegalArgumentException("Payer not found"));

        if (!membershipRepository
                .existsByUser_IdAndExpenseGroup_Id(payerId, groupId)) {
            throw new IllegalArgumentException("Payer is not a member of this group");
        }

        for (Long participantId : sortedParticipantsIds) {
            if (!membershipRepository
                    .existsByUser_IdAndExpenseGroup_Id(participantId, groupId)) {
                throw new IllegalArgumentException(
                        "Every participant must be a member of this group");
            }
        }

        Map<Long, User> usersById = userRepository
                .findAllById(sortedParticipantsIds)
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));

        Expense expense = expenseRepository.save(new Expense(
                group, payer, description, amount, category, expenseDate));

        List<BigDecimal> shares =
                splitCalculator.calculateShares(amount, sortedParticipantsIds.size());

        List<ExpenseSplit> splits = new ArrayList<>();

        for (int i = 0; i < sortedParticipantsIds.size(); i++) {
            Long participantId = sortedParticipantsIds.get(i);
            splits.add(new ExpenseSplit(
                    expense,
                    usersById.get(participantId),
                    shares.get(i)
            ));
        }

        splitRepository.saveAll(splits);
        return expense;
    }

    @Transactional(readOnly = true)
    public List<Expense> getGroupExpenses(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new IllegalArgumentException("Group not found");
        }

        return expenseRepository
                .findByExpenseGroup_IdOrderByExpenseDateDesc(groupId);
    }
}
