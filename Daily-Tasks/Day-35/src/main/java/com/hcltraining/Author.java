package com.hcltraining;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
public class Author {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String author;

    // Inverse side. Book.writer owns the foreign key.
    @OneToMany(mappedBy = "writer")
    private List<Book> books = new ArrayList<>();

    public List<Book> getBooks() { return books; }

    protected Author() {} // JPA uses the no-argument constructor.

    public Author(String name) {
        this.author = name;
    }

    public Long getId() { return id; }
    public String getName() { return author; }
}
