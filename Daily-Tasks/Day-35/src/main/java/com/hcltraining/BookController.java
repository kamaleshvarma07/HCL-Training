package com.hcltraining;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import com.hcltraining.BookDtos.*;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(produces = {"application/json", "application/xml"})
public class BookController {
    private final BookService service;

    BookController(BookService service) {
        this.service = service;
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
        Page<BookResponse> result = service.search(title, author, page, size, sort, direction);
        return ResponseEntity.ok()
                .header("X-Total-Count", Long.toString(result.getTotalElements()))
                .header("X-Total-Pages", Integer.toString(result.getTotalPages()))
                .body(result.getContent());
    }

    @Operation(summary = "Read a book", description = "Use the book ID returned by POST /books.")
    @ApiResponse(responseCode = "200", description = "The requested book")
    @GetMapping("/books/{id}")
    public BookResponse get(@Parameter(example = "1") @PathVariable long id) {
        return service.get(id);
    }

    @Operation(summary = "Create a book", description = "Supply a nonblank title and author. The server assigns book and author IDs.")
    @ApiResponse(responseCode = "201", description = "Created book with its URL in the Location header")
    @PostMapping(path = "/books", consumes = "application/json")
    public ResponseEntity<BookResponse> create(@Valid @RequestBody BookRequest book) {
        BookResponse created = service.create(book);
        return ResponseEntity.created(URI.create("/books/" + created.id())).body(created);
    }

    @Operation(summary = "Replace a book", description = "Send both title and author. Omitting ISBN clears it.")
    @ApiResponse(responseCode = "200", description = "Replaced book")
    @PutMapping(path = "/books/{id}", consumes = "application/json")
    public BookResponse replace(@Parameter(example = "1") @PathVariable long id, @Valid @RequestBody BookRequest book) {
        return service.replace(id, book);
    }

    @Operation(summary = "Delete a book", description = "Remove the book by ID. A second deletion returns 404.")
    @ApiResponse(responseCode = "204", description = "Book deleted. No response body.")
    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@Parameter(example = "1") @PathVariable long id) {
        service.delete(id);
    }
    // Only supplied fields change. Validate everything before replacing the stored record.
    @Operation(summary = "Edit selected fields", description = "Provide at least one of title, author or isbn. Omitted fields stay unchanged.")
    @ApiResponse(responseCode = "200", description = "Updated book")
    @PatchMapping(path = "/books/{id}", consumes = "application/json")
    public BookResponse patch(@Parameter(example = "1") @PathVariable long id, @RequestBody Map<String, Object> changes) {
        return service.patch(id, changes);
    }

    // Filter by exact author ID so a search for Sam does not also return Samantha.
    @Operation(summary = "List books by author", description = "Use authorId from a book response. Known authors can have an empty list.")
    @ApiResponse(responseCode = "200", description = "Books belonging to this author")
    @GetMapping("/authors/{id}/books")
    public List<BookResponse> byAuthor(@Parameter(example = "1") @PathVariable long id) {
        return service.byAuthor(id);
    }
}
