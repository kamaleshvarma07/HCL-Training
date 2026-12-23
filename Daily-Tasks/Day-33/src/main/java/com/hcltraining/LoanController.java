package com.hcltraining;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/loans")
public class LoanController {
    record Request(@NotEmpty @Schema(example = "[1,2]") List<@NotNull @Positive Long> bookIds) {}
    record Status(long id, boolean borrowed, long version) {}

    private final BorrowService service;
    private final BookRepository books;

    public LoanController(BorrowService service, BookRepository books) {
        this.service = service;
        this.books = books;
    }

    @Operation(summary = "Borrow all requested books", description = "A missing (404) or unavailable (409) book cancels the batch.")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrow(@Valid @RequestBody Request request) {
        service.borrow(request.bookIds());
    }

    @Operation(summary = "Read borrowing status and version")
    @GetMapping("/{id}")
    public Status status(@PathVariable long id) {
        Book book = books.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return new Status(id, book.isBorrowed(), book.getVersion());
    }
}
