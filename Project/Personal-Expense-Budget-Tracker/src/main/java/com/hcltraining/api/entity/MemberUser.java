package com.hcltraining.api.entity;

import jakarta.persistence.*;

// Existing reference data is mapped for relationships only. There is no public write API here.
@Entity
@Table(name = "app_user")
public class MemberUser {
    @Id
    @Column(name = "user_id")
    private Integer id;

    @Column(name = "email", nullable = false, length = 254)
    private String email;

    @Column(name = "display_name", nullable = false, length = 100)
    private String name;
}
