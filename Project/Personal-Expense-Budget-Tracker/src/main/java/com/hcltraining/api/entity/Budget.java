package com.hcltraining.api.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;

// MySQL stores the first day of the month and enforces one limit per household/category/month.
@Entity
@Table(name = "budget")
public class Budget {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "budget_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "budget_month", nullable = false)
    private LocalDate month;

    @Column(name = "limit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal limit;

    protected Budget() { }

    public Budget(Household household, Category category, LocalDate month, BigDecimal limit) {
        this.household = household;
        this.category = category;
        this.month = month;
        this.limit = limit;
    }

    public Integer getId() { return id; }
    public Household getHousehold() { return household; }
    public Category getCategory() { return category; }
    public LocalDate getMonth() { return month; }
    public BigDecimal getLimit() { return limit; }

    public void changeLimit(BigDecimal limit) { this.limit = limit; }
}
