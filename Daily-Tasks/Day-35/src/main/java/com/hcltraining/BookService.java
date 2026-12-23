package com.hcltraining;

import com.hcltraining.BookDtos.*;
import jakarta.validation.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class BookService {
    private final Validator validator;

    private final BookRepository books;
    private final AuthorRepository authors;

    BookService(Validator validator, BookRepository books, AuthorRepository authors) {
        this.validator = validator;
        this.books = books;
        this.authors = authors;
    }

    private BookResponse response(Book book) {
        Author writer = book.getWriter();
        return new BookResponse(book.getId(), book.getTitle(), writer.getName(), writer.getId(), book.getIsbn());
    }

    private Book required(long id) {
        return books.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    // Reuse the author so all their books expose the same authorId.
    private BookResponse save(Book book, BookRequest input) {
        Author writer = authors.findByAuthor(input.author())
                .orElseGet(() -> authors.save(new Author(input.author())));
        book.update(input.title(), writer, input.isbn());
        return response(books.save(book));
    }
    public Page<BookResponse> search(String title, String author, int page, int size,
                                     String sort, String direction) {
        if (size < 1 || size > 100) {
            throw new InvalidField("size", "Use a size from 1 to 100");
        }
        if (page < 0 || (long) page * size > Integer.MAX_VALUE) {
            throw new InvalidField("page", "Use a nonnegative page and size 1 to 100");
        }
        if (!Set.of("title", "id").contains(sort)) {
            throw new InvalidField("sort", "Use id or title");
        }
        Sort.Direction order = Sort.Direction.fromOptionalString(direction)
                .orElseThrow(() -> new InvalidField("direction", "Use asc or desc"));
        Sort sorting = Sort.by(order, sort);
        if (sort.equals("title")) {
            sorting = sorting.and(Sort.by("id")); // Stable order for duplicate titles.
        }
        Page<Book> result = books.search(title, author, PageRequest.of(page, size, sorting));
        return result.map(this::response);
    }

    public BookResponse get(long id) {
        return response(required(id));
    }

    @Transactional
    public BookResponse create(BookRequest book) {
        return save(new Book(), book);
    }

    @Transactional
    public BookResponse replace(long id, BookRequest book) {
        return save(required(id), book);
    }

    @Transactional
    public void delete(long id) {
        books.delete(required(id));
    }

    @Transactional
    public BookResponse patch(long id, Map<String, Object> changes) {
        BookResponse current = get(id);
        if (changes.isEmpty() || !Set.of("title", "author", "isbn").containsAll(changes.keySet())) {
            throw new InvalidField("body", "provide title, author or isbn only");
        }
        BookRequest merged = new BookRequest(
                text(changes, "title", current.title()),
                text(changes, "author", current.author()),
                text(changes, "isbn", current.isbn()));

        // Validate the complete record before writing a partial edit.
        var errors = validator.validate(merged);
        if (!errors.isEmpty()) {
            throw new ConstraintViolationException(errors);
        }
        return replace(id, merged);
    }

    private String text(Map<String, Object> changes, String field, String previous) {
        Object value = changes.getOrDefault(field, previous);
        if (value != null && !(value instanceof String)) {
            throw new InvalidField(field, "must be text");
        }
        return (String) value;
    }

    public List<BookResponse> byAuthor(long id) {
        if (!authors.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return books.booksForAuthor(id).stream().map(this::response).toList();
    }
}
