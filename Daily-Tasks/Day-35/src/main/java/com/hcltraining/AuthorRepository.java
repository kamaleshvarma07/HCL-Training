package com.hcltraining;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByAuthor(String name);

    // Spring derives a case-insensitive substring search from this method name.
    List<Author> findByAuthorContainingIgnoreCase(String name);
}
