package com.hcltraining;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Synchronized methods protect the shared in-memory records during each request.
@RestController
@RequestMapping(produces = {"application/json", "application/xml"})
public class BookController {
    record BookRequest(@Schema(example = "River") @NotBlank @Size(max = 200) String title,
                       @Schema(example = "Sam") @NotBlank @Size(max = 100) String author,
                       @Schema(example = "9780306406157", nullable = true, description = "Optional ISBN-10 or ISBN-13")
                       @ValidIsbn String isbn) {}
    record BookResponse(long id, String title, String author, long authorId, @Schema(nullable = true) String isbn) {}

    private final Validator validator;

    BookController(Validator validator) {
        this.validator = validator;
    }

    // Keep author IDs stable even if an author temporarily has no books.
    private final Map<String, Long> authors = new HashMap<>();

    private final Map<Long, BookRequest> books = new LinkedHashMap<>();
    private long nextId = 1;

    private BookResponse response(long id, BookRequest book) {
        long authorId = authors.computeIfAbsent(book.author(), name -> authors.size() + 1L);
        return new BookResponse(id, book.title(), book.author(), authorId, book.isbn());
    }

    // Search both fields using case-insensitive partial matches.
    private boolean matches(String value, String query) {
        return value.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }

    @Operation(summary = "Search books", description = "Filter by title and author using case-insensitive partial matches. Omit both to list all.")
    @ApiResponse(responseCode = "200", description = "Matching books or an empty list")
    @GetMapping("/books")
    public synchronized List<BookResponse> search(@Parameter(example = "riv") @RequestParam(defaultValue = "") String title,
                                                  @Parameter(example = "sam") @RequestParam(defaultValue = "") String author) {
        return books.entrySet().stream()
                .filter(e -> matches(e.getValue().title(), title))
                .filter(e -> matches(e.getValue().author(), author))
                .map(e -> response(e.getKey(), e.getValue()))
                .toList();
    }

    @Operation(summary = "Read a book", description = "Use the book ID returned by POST /books.")
    @ApiResponse(responseCode = "200", description = "The requested book")
    @GetMapping("/books/{id}")
    public synchronized BookResponse get(@Parameter(example = "1") @PathVariable long id) {
        BookRequest book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return response(id, book);
    }

    @Operation(summary = "Create a book", description = "Supply a nonblank title and author. The server assigns book and author IDs.")
    @ApiResponse(responseCode = "201", description = "Created book with its URL in the Location header")
    @PostMapping(path = "/books", consumes = "application/json")
    public synchronized ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest book) {
        long id = nextId++;
        books.put(id, book);
        return ResponseEntity.created(URI.create("/books/" + id)).body(response(id, book));
    }

    @Operation(summary = "Replace a book", description = "Send both title and author. Omitting ISBN clears it.")
    @ApiResponse(responseCode = "200", description = "Replaced book")
    @PutMapping(path = "/books/{id}", consumes = "application/json")
    public synchronized BookResponse replace(@Parameter(example = "1") @PathVariable long id, @Valid @RequestBody BookRequest book) {
        if (books.replace(id, book) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return response(id, book);
    }

    @Operation(summary = "Delete a book", description = "Remove the book by ID. A second deletion returns 404.")
    @ApiResponse(responseCode = "204", description = "Book deleted. No response body.")
    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public synchronized void delete(@Parameter(example = "1") @PathVariable long id) {
        if (books.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
    // Only supplied fields change. Validate everything before replacing the stored record.
    @Operation(summary = "Edit selected fields", description = "Provide at least one of title, author or isbn. Omitted fields stay unchanged.")
    @ApiResponse(responseCode = "200", description = "Updated book")
    @PatchMapping(path = "/books/{id}", consumes = "application/json")
    public synchronized BookResponse patch(@Parameter(example = "1") @PathVariable long id, @RequestBody Map<String, Object> changes) {
        BookResponse current = get(id);
        if (changes.isEmpty() || !Set.of("title", "author", "isbn").containsAll(changes.keySet())) {
            throw new InvalidField("body", "provide title, author or isbn only");
        }
        BookRequest merged = new BookRequest(
                text(changes, "title", current.title()),
                text(changes, "author", current.author()),
                text(changes, "isbn", current.isbn()));

        // Calling replace directly bypasses Spring MVC, so validate the merged DTO here.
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
    // Filter by exact author ID so a search for Sam does not also return Samantha.
    @Operation(summary = "List books by author", description = "Use authorId from a book response. Known authors can have an empty list.")
    @ApiResponse(responseCode = "200", description = "Books belonging to this author")
    @GetMapping("/authors/{id}/books")
    public synchronized List<BookResponse> byAuthor(@Parameter(example = "1") @PathVariable long id) {
        if (!authors.containsValue(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return search("", "").stream().filter(book -> book.authorId() == id).toList();
    }
}
