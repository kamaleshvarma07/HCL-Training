package com.hcltraining;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitleContainingIgnoreCaseOrderById(String title);

    List<Book> findByWriterInAndTitleContainingIgnoreCaseOrderById(List<Author> writers, String title);

    // JPQL uses Java entity properties. JOIN FETCH also loads the matching writer.
    @Query("select b from Book b join fetch b.writer w where w.id = :authorId order by b.id")
    List<Book> booksForAuthor(@Param("authorId") long authorId);
}
