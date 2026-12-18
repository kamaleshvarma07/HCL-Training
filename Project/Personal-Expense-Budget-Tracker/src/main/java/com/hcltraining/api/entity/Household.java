package com.hcltraining.api.entity;

import jakarta.persistence.*;

// The owner of accounts and budgets is a household, even when it has only one member.
@Entity
@Table(name = "household")
public class Household {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "household_id")
    private Integer id;

    @Column(name = "display_name", nullable = false, length = 100)
    private String name;

    protected Household() { }

    public Integer getId() { return id; }
    public String getName() { return name; }
}
