package com.hcltraining.api.entity;

import jakarta.persistence.*;

// Existing reference data is mapped for relationships only. There is no public write API here.
@Entity
@Table(name = "tag")
public class Tag {
    @Id
    @Column(name = "tag_id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "household_id")
    private Household household;

    @Column(name = "tag_name", nullable = false, length = 80)
    private String name;
}
