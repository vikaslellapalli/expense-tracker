package com.vikaslellapalli.expense_tracker.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "group_memberships",
       uniqueConstraints = @UniqueConstraint(
               columnNames = {"user_id", "expense_group_id"}
       )
)
public class GroupMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "expense_group_id", nullable = false)
    private ExpenseGroup expenseGroup;

    @Column(nullable = false)
    private LocalDateTime joinedAt;

    protected GroupMembership() {
        // Required by JPA
    }

    public GroupMembership(User user, ExpenseGroup expenseGroup) {
        this.user = user;
        this.expenseGroup = expenseGroup;
    }

    @PrePersist
    protected void onCreate() {
        joinedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public ExpenseGroup getExpenseGroup() {
        return expenseGroup;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
}
