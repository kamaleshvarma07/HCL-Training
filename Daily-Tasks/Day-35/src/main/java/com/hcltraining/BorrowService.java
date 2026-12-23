package com.hcltraining;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BorrowService {
    private final BookRepository books;

    public BorrowService(BookRepository books) {
        this.books = books;
    }

    public record Status(long id, boolean borrowed, long version) {}

    @Transactional(readOnly = true)
    public Status status(long id) {
        Book book = books.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new Status(id, book.isBorrowed(), book.getVersion());
    }

    @Transactional
    public void borrow(List<Long> ids) {
        for (Long id : ids) {
            Book book = books.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (book.isBorrowed()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Book already borrowed");
            }
            book.borrow();
            // Flush sends SQL without committing. A later failure rolls back the whole batch.
            books.flush();
        }
    }
}
