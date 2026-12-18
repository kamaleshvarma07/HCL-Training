package com.hcltraining.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

// Existing scheduled entries keep their rule link. This API does not schedule new occurrences.
@Entity
@Table(name = "recurring_rule")
public class RecurringRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recurring_rule_id")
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

    @Column(name = "first_due_date", nullable = false)
    private LocalDate firstDue;

    @Column(name = "day_of_month", nullable = false)
    private Integer day;

    @Column(name = "description", nullable = false, length = 255)
    private String description;

    protected RecurringRule() { }

    public Integer getId() { return id; }
    public Account getAccount() { return account; }
    public Category getCategory() { return category; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getFirstDue() { return firstDue; }
    public Integer getDay() { return day; }
    public String getDescription() { return description; }
}
