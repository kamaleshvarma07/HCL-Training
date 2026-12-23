package com.hcltraining;

import jakarta.persistence.*;

@Entity
@Table(name = "authors")
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String author;

    protected Author() {} // JPA uses the no-argument constructor.

    public Author(String name) {
        this.author = name;
    }

    public Long getId() { return id; }
    public String getName() { return author; }
}
