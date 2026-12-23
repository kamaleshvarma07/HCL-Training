package com.hcltraining;

import java.net.URI;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Synchronized methods protect the shared in-memory records during each request.
@RestController
@RequestMapping(produces = {"application/json", "application/xml"})
public class BookController {
    record BookRequest(String title, String author) {}
    record BookResponse(long id, String title, String author, long authorId) {}

    // Keep author IDs stable even if an author temporarily has no books.
    private final Map<String, Long> authors = new HashMap<>();

    private final Map<Long, BookRequest> books = new LinkedHashMap<>();
    private long nextId = 1;

    private BookResponse response(long id, BookRequest book) {
        long authorId = authors.computeIfAbsent(book.author(), name -> authors.size() + 1L);
        return new BookResponse(id, book.title(), book.author(), authorId);
    }

    // Search both fields using case-insensitive partial matches.
    private boolean matches(String value, String query) {
        return value.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }

    @GetMapping("/books")
    public synchronized List<BookResponse> search(@RequestParam(defaultValue = "") String title,
                                                  @RequestParam(defaultValue = "") String author) {
        return books.entrySet().stream()
                .filter(e -> matches(e.getValue().title(), title))
                .filter(e -> matches(e.getValue().author(), author))
                .map(e -> response(e.getKey(), e.getValue()))
                .toList();
    }

    @GetMapping("/books/{id}")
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

    @PostMapping(path = "/books", consumes = "application/json")
    public synchronized ResponseEntity<BookResponse> create(@RequestBody BookRequest book) {
        check(book);
        long id = nextId++;
        books.put(id, book);
        return ResponseEntity.created(URI.create("/books/" + id)).body(response(id, book));
    }

    @PutMapping(path = "/books/{id}", consumes = "application/json")
    public synchronized BookResponse replace(@PathVariable long id, @RequestBody BookRequest book) {
        check(book);
        if (books.replace(id, book) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return response(id, book);
    }

    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public synchronized void delete(@PathVariable long id) {
        if (books.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
    // Only supplied fields change. Validate everything before replacing the stored record.
    @PatchMapping(path = "/books/{id}", consumes = "application/json")
    public synchronized BookResponse patch(@PathVariable long id, @RequestBody Map<String, Object> changes) {
        BookResponse current = get(id);
        if (changes.isEmpty() || !Set.of("title", "author").containsAll(changes.keySet())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        Object title = changes.getOrDefault("title", current.title());
        Object author = changes.getOrDefault("author", current.author());
        if (!(title instanceof String newTitle) || !(author instanceof String newAuthor)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return replace(id, new BookRequest(newTitle, newAuthor));
    }

    // Filter by exact author ID so a search for Sam does not also return Samantha.
    @GetMapping("/authors/{id}/books")
    public synchronized List<BookResponse> byAuthor(@PathVariable long id) {
        if (!authors.containsValue(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return search("", "").stream().filter(book -> book.authorId() == id).toList();
    }
}
