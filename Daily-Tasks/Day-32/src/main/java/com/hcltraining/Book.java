package com.hcltraining;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    // Multiple books can reference the same author row.
    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private Author writer;

    @Column(length = 25)
    private String isbn;

    protected Book() {}

    public void update(String title, Author writer, String isbn) {
        this.title = title;
        this.writer = writer;
        this.isbn = isbn;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Author getWriter() { return writer; }
    public String getIsbn() { return isbn; }
}
