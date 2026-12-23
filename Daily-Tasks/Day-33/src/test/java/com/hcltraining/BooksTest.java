package com.hcltraining;

import jakarta.persistence.EntityManagerFactory;
import java.util.*;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

// No test-wide transaction: each service call must commit or roll back on its own.
@SpringBootTest(properties = {"spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=OFF"})
class BooksTest {
    @Autowired BookRepository books;
    @Autowired AuthorRepository authors;
    @Autowired BorrowService service;
    @Autowired BookController controller;
    @Autowired EntityManagerFactory factory;
    private final List<Book> fixtures = new ArrayList<>();
    private final List<Author> writers = new ArrayList<>();
    private final String prefix = UUID.randomUUID().toString();
    private Statistics stats;

    @BeforeEach
    void setup() {
        stats = factory.unwrap(SessionFactory.class).getStatistics();
        for (String title : List.of("Ocean", "River", "Sky")) {
            Author writer = authors.save(new Author(prefix + title));
            writers.add(writer);
            Book book = new Book();
            book.update(title, writer, null);
            fixtures.add(books.save(book));
        }
    }

    @AfterEach
    void cleanup() {
        books.deleteAllByIdInBatch(fixtures.stream().map(Book::getId).toList());
        authors.deleteAllByIdInBatch(writers.stream().map(Author::getId).toList());
    }

    @Test
    void pageLoadsWritersWithoutExtraSelects() {
        stats.clear();
        var page = controller.search("", prefix, 0, 2, "title", "desc");
        assertEquals("3", page.getHeaders().getFirst("X-Total-Count"));
        assertEquals("2", page.getHeaders().getFirst("X-Total-Pages"));
        assertEquals(List.of("Sky", "River"), page.getBody().stream().map(BookController.BookResponse::title).toList());
        assertEquals(prefix + "Sky", page.getBody().get(0).author());
        assertEquals(2, stats.getPrepareStatementCount()); // One page plus one count.
        assertEquals(0, stats.getEntityFetchCount());
        assertEquals("Ocean", controller.search("", prefix, 1, 2, "title", "desc").getBody().get(0).title());
    }

    @Test
    void flushedUpdateRollsBackWhenSecondBookIsUnavailable() {
        Long first = fixtures.get(0).getId();
        Long second = fixtures.get(1).getId();
        service.borrow(List.of(second));
        stats.clear();
        var error = assertThrows(ResponseStatusException.class, () -> service.borrow(List.of(first, second)));
        assertEquals(409, error.getStatusCode().value());
        assertEquals(1, stats.getEntityUpdateCount()); // SQL really ran before failure.
        Book reloaded = books.findById(first).orElseThrow();
        assertFalse(reloaded.isBorrowed());
        assertEquals(0, reloaded.getVersion());
        assertTrue(books.findById(second).orElseThrow().isBorrowed());
    }

    @Test
    void staleVersionCannotOverwriteBorrow() {
        Long id = fixtures.get(0).getId();
        Book stale = books.findById(id).orElseThrow();
        service.borrow(List.of(id));
        stale.update("Outdated title", writers.get(0), null);
        assertThrows(OptimisticLockingFailureException.class, () -> books.saveAndFlush(stale));
        Book current = books.findById(id).orElseThrow();
        assertEquals("Ocean", current.getTitle());
        assertTrue(current.isBorrowed());
        assertEquals(1, current.getVersion());
    }
}
