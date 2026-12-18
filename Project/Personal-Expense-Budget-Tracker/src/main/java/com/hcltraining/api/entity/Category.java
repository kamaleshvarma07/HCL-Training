package com.hcltraining.api.entity;

import jakarta.persistence.*;

// The SQL catalogue has one global unique key, with no household column.
@Entity
@Table(name = "category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer id;

    @Column(name = "category_key", nullable = false, length = 80)
    private String key;

    protected Category() { }

    public Category(String key) {
        this.key = key;
    }

    public Integer getId() { return id; }
    public String getKey() { return key; }

    public void rename(String key) { this.key = key; }
}
