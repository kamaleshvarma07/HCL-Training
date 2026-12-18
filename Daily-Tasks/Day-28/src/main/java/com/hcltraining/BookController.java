package com.hcltraining;

import java.net.URI;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/books")
public class BookController {
    record BookRequest(String title, String author) {}
    record BookResponse(long id, String title, String author) {}

    private final Map<Long, BookRequest> books = new LinkedHashMap<>();
    private long nextId = 1;

    private BookResponse response(long id, BookRequest book) {
        return new BookResponse(id, book.title(), book.author());
    }

    private boolean matches(String value, String query) {
        return value.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }

    @GetMapping
    public synchronized List<BookResponse> search(@RequestParam(defaultValue = "") String title,
                                                  @RequestParam(defaultValue = "") String author) {
        return books.entrySet().stream()
                .filter(e -> matches(e.getValue().title(), title))
                .filter(e -> matches(e.getValue().author(), author))
                .map(e -> response(e.getKey(), e.getValue()))
                .toList();
    }

    @GetMapping("/{id}")
    public synchronized BookResponse get(@PathVariable long id) {
        BookRequest book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return response(id, book);
    }

    private void check(BookRequest book) {
        if (book.title() == null || book.title().isBlank()
                || book.author() == null || book.author().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping
    public synchronized ResponseEntity<BookResponse> create(@RequestBody BookRequest book) {
        check(book);
        long id = nextId++;
        books.put(id, book);
        return ResponseEntity.created(URI.create("/books/" + id)).body(response(id, book));
    }

    @PutMapping("/{id}")
    public synchronized BookResponse replace(@PathVariable long id, @RequestBody BookRequest book) {
        check(book);
        if (books.replace(id, book) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return response(id, book);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public synchronized void delete(@PathVariable long id) {
        if (books.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
}
