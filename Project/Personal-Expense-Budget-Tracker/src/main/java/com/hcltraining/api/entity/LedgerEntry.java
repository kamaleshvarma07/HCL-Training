package com.hcltraining.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// The child owns the foreign keys. No cascade can accidentally remove an account or category.
@Entity
@Table(name = "txn")
public class LedgerEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "txn_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "txn_type", nullable = false, length = 8)
    private String type;

    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(name = "txn_date", nullable = false)
    private LocalDate date;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "recurring_rule_id", nullable = true)
    private RecurringRule rule;

    @Column(name = "scheduled_occurrence_date", nullable = true)
    private LocalDate occurrence;

    protected LedgerEntry() { }

    public LedgerEntry(Account account, Category category, String type, BigDecimal amount,
                       LocalDate date, String description) {
        this.account = account;
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public Integer getId() { return id; }
    public Account getAccount() { return account; }
    public Category getCategory() { return category; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public RecurringRule getRule() { return rule; }
    public LocalDate getOccurrence() { return occurrence; }

    // An edit retains the account, generated ID and any existing schedule information.
    public void revise(Category category, String type, BigDecimal amount, LocalDate date, String description) {
        this.category = category;
        this.type = type;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public BigDecimal signedAmount() {
        return "INCOME".equals(type) ? amount : amount.negate();
    }
}
