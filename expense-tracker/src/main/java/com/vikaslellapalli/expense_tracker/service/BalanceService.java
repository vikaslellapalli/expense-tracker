package com.vikaslellapalli.expense_tracker.service;

import com.vikaslellapalli.expense_tracker.dto.SettlementResponse;
import com.vikaslellapalli.expense_tracker.entity.Expense;
import com.vikaslellapalli.expense_tracker.entity.ExpenseSplit;
import com.vikaslellapalli.expense_tracker.repository.ExpenseGroupRepository;
import com.vikaslellapalli.expense_tracker.repository.ExpenseRepository;
import com.vikaslellapalli.expense_tracker.repository.ExpenseSplitRepository;
import com.vikaslellapalli.expense_tracker.repository.GroupMembershipRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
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


    @Transactional(readOnly = true)
    public List<SettlementResponse> simplifyDebts(Long groupId) {
        Map<Long, BigDecimal> balances = calculateNetBalances(groupId);

        List<MutableBalance> debtors = new ArrayList<>();
        List<MutableBalance> creditors = new ArrayList<>();

        balances.forEach((userId, balance) -> {
            if (balance.signum() < 0) {
                debtors.add(new MutableBalance(userId, balance.abs()));
            } else if (balance.signum() > 0) {
                creditors.add(new MutableBalance(userId, balance));
            }
        });

        List<SettlementResponse> settlements = new ArrayList<>();
        int debtorIndex = 0;
        int creditorIndex = 0;

        while (debtorIndex < debtors.size()
                && creditorIndex < creditors.size()) {
            MutableBalance debtor = debtors.get(debtorIndex);
            MutableBalance creditor = creditors.get(creditorIndex);

            BigDecimal payment = debtor.remaining.min(creditor.remaining);

            settlements.add(new SettlementResponse(
                    debtor.userId,
                    creditor.userId,
                    payment
            ));

            debtor.remaining = debtor.remaining.subtract(payment);
            creditor.remaining = creditor.remaining.subtract(payment);

            if (debtor.remaining.signum() == 0) {
                debtorIndex++;
            }
            if (creditor.remaining.signum() == 0) {
                creditorIndex++;
            }
        }

        return settlements;
    }

    private static class MutableBalance {
        private final Long userId;
        private BigDecimal remaining;

        private MutableBalance(Long userId, BigDecimal remaining) {
            this.userId = userId;
            this.remaining = remaining;
        }
    }
}