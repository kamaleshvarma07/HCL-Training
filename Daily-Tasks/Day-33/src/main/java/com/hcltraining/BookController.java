package com.hcltraining;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.springframework.data.domain.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

// Each write commits the book and its author together.
@Transactional
@RestController
@RequestMapping(produces = {"application/json", "application/xml"})
public class BookController {
    record BookRequest(@Schema(example = "River") @NotBlank @Size(max = 200) String title,
                       @Schema(example = "Sam") @NotBlank @Size(max = 100) String author,
                       @Schema(example = "9780306406157", nullable = true, description = "Optional ISBN-10 or ISBN-13")
                       @ValidIsbn String isbn) {}
    record BookResponse(long id, String title, String author, long authorId, @Schema(nullable = true) String isbn) {}

    private final Validator validator;

    private final BookRepository books;
    private final AuthorRepository authors;

    BookController(Validator validator, BookRepository books, AuthorRepository authors) {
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
    @Operation(summary = "Search books", description = "Filter by title and author using case-insensitive partial matches. Pages start at zero. Sort by id or title in asc or desc order.")
    @ApiResponse(responseCode = "200", description = "Matching books or an empty list")
    @GetMapping("/books")
    public ResponseEntity<List<BookResponse>> search(
            @RequestParam(defaultValue = "") String title,
            @RequestParam(defaultValue = "") String author,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction) {
        if (page < 0 || size < 1 || size > 100 || (long) page * size > Integer.MAX_VALUE) {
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
        return ResponseEntity.ok()
                .header("X-Total-Count", Long.toString(result.getTotalElements()))
                .header("X-Total-Pages", Integer.toString(result.getTotalPages()))
                .body(result.map(this::response).getContent());
    }

    @Operation(summary = "Read a book", description = "Use the book ID returned by POST /books.")
    @ApiResponse(responseCode = "200", description = "The requested book")
    @GetMapping("/books/{id}")
    public BookResponse get(@Parameter(example = "1") @PathVariable long id) {
        return response(required(id));
    }

    @Operation(summary = "Create a book", description = "Supply a nonblank title and author. The server assigns book and author IDs.")
    @ApiResponse(responseCode = "201", description = "Created book with its URL in the Location header")
    @PostMapping(path = "/books", consumes = "application/json")
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest book) {
        BookResponse created = save(new Book(), book);
        return ResponseEntity.created(URI.create("/books/" + created.id())).body(created);
    }

    @Operation(summary = "Replace a book", description = "Send both title and author. Omitting ISBN clears it.")
    @ApiResponse(responseCode = "200", description = "Replaced book")
    @PutMapping(path = "/books/{id}", consumes = "application/json")
    public BookResponse replace(@Parameter(example = "1") @PathVariable long id, @Valid @RequestBody BookRequest book) {
        return save(required(id), book);
    }

    @Operation(summary = "Delete a book", description = "Remove the book by ID. A second deletion returns 404.")
    @ApiResponse(responseCode = "204", description = "Book deleted. No response body.")
    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(example = "1") @PathVariable long id) {
        books.delete(required(id));
    }
    // Only supplied fields change. Validate everything before replacing the stored record.
    @Operation(summary = "Edit selected fields", description = "Provide at least one of title, author or isbn. Omitted fields stay unchanged.")
    @ApiResponse(responseCode = "200", description = "Updated book")
    @PatchMapping(path = "/books/{id}", consumes = "application/json")
    public BookResponse patch(@Parameter(example = "1") @PathVariable long id, @RequestBody Map<String, Object> changes) {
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
    public List<BookResponse> byAuthor(@Parameter(example = "1") @PathVariable long id) {
        if (!authors.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return books.booksForAuthor(id).stream().map(this::response).toList();
    }
}
