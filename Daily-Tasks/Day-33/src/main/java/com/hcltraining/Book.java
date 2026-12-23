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
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private Author writer;

    @Column(length = 25)
    private String isbn;

    @Column(nullable = false)
    private boolean borrowed;

    // Hibernate checks this value in the UPDATE and increments it on success.
    @Version
    private long version;

    public long getVersion() { return version; }
    public boolean isBorrowed() { return borrowed; }
    public void borrow() { borrowed = true; }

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
