package com.hcltraining;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
    // Fetch the to-one association with the page. The count needs no entity fetch.
    String FILTER = " where locate(lower(:title), lower(b.title)) > 0 "
            + "and locate(lower(:author), lower(w.author)) > 0";

    @Query(value = "select b from Book b join fetch b.writer w" + FILTER,
           countQuery = "select count(b) from Book b join b.writer w" + FILTER)
    Page<Book> search(@Param("title") String title, @Param("author") String author, Pageable page);

    // JPQL uses Java entity properties. JOIN FETCH also loads the matching writer.
    @Query("select b from Book b join fetch b.writer w where w.id = :authorId order by b.id")
    List<Book> booksForAuthor(@Param("authorId") long authorId);
}
