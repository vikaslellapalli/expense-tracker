package com.vikaslellapalli.expense_tracker.service;

import com.vikaslellapalli.expense_tracker.entity.Expense;
import com.vikaslellapalli.expense_tracker.entity.ExpenseSplit;
import com.vikaslellapalli.expense_tracker.repository.ExpenseGroupRepository;
import com.vikaslellapalli.expense_tracker.repository.ExpenseRepository;
import com.vikaslellapalli.expense_tracker.repository.ExpenseSplitRepository;
import com.vikaslellapalli.expense_tracker.repository.GroupMembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class BalanceService {

    private final ExpenseGroupRepository groupRepository;
    private final GroupMembershipRepository membershipRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository splitRepository;

    public BalanceService(
            ExpenseGroupRepository groupRepository,
            GroupMembershipRepository membershipRepository,
            ExpenseRepository expenseRepository,
            ExpenseSplitRepository splitRepository) {
        this.groupRepository = groupRepository;
        this.membershipRepository = membershipRepository;
        this.expenseRepository = expenseRepository;
        this.splitRepository = splitRepository;
    }

    @Transactional(readOnly = true)
    public Map<Long, BigDecimal> calculateNetBalances(Long groupId) {
        if (!groupRepository.existsById(groupId)) {
            throw new IllegalArgumentException("Group not found");
        }

        Map<Long, BigDecimal> balances = new TreeMap<>();

        membershipRepository.findByExpenseGroup_Id(groupId)
                .forEach(membership ->
                        balances.put(membership.getUser().getId(), BigDecimal.ZERO));

        List<Expense> expenses =
                expenseRepository.findByExpenseGroup_IdOrderByExpenseDateDesc(groupId);

        Map<Long, List<ExpenseSplit>> splitsByExpense =
                splitRepository.findByExpense_ExpenseGroup_Id(groupId)
                        .stream()
                        .collect(Collectors.groupingBy(
                                split -> split.getExpense().getId()));

        for (Expense expense : expenses) {
            balances.merge(
                    expense.getPaidBy().getId(),
                    expense.getAmount(),
                    BigDecimal::add
            );

            for (ExpenseSplit split :
                    splitsByExpense.getOrDefault(expense.getId(), List.of())) {
                balances.merge(
                        split.getUser().getId(),
                        split.getShareAmount().negate(),
                        BigDecimal::add
                );
            }
        }

        return balances;
    }
}