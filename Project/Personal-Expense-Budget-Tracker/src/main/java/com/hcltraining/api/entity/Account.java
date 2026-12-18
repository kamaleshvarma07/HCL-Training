package com.hcltraining.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

// Many accounts share a household. LAZY avoids loading the parent just to read an account.
@Entity
@Table(name = "account")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id", nullable = false)
    private Household household;

    @Column(name = "account_name", nullable = false, length = 100)
    private String name;

    @Column(name = "account_type", nullable = false, length = 8)
    private String type;

    @Column(name = "opening_balance", nullable = false, precision = 12, scale = 2)
    private BigDecimal openingBalance;

    protected Account() { }

    public Account(Household household, String name, String type, BigDecimal openingBalance) {
        this.household = household;
        this.name = name;
        this.type = type;
        this.openingBalance = openingBalance;
    }

    public Integer getId() { return id; }
    public Household getHousehold() { return household; }
    public String getName() { return name; }
    public String getType() { return type; }
    public BigDecimal getOpeningBalance() { return openingBalance; }

    public void revise(String name, String type, BigDecimal openingBalance) {
        this.name = name;
        this.type = type;
        this.openingBalance = openingBalance;
    }
}
