package com.hcltraining;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestController
@RequestMapping("/loans")
public class LoanController {
    record Request(@NotEmpty @Schema(example = "[1,2]") List<@NotNull @Positive Long> bookIds) {}

    private final BorrowService service;

    public LoanController(BorrowService service) {
        this.service = service;
    }

    @Operation(summary = "Borrow all requested books", description = "A missing (404) or unavailable (409) book cancels the batch.")
    @ApiResponse(responseCode = "204", description = "Borrowed the whole batch")
    @ApiResponse(responseCode = "400", description = "Supply positive book IDs")
    @ApiResponse(responseCode = "404", description = "Missing book")
    @ApiResponse(responseCode = "409", description = "Borrow conflict, batch rolled back")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrow(@Valid @RequestBody Request request) {
        service.borrow(request.bookIds());
    }

    @Operation(summary = "Read borrowing status and version")
    @ApiResponse(responseCode = "200", description = "Current loan status", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "404", description = "Missing book")
    @GetMapping("/{id}")
    public BorrowService.Status status(@PathVariable long id) {
        return service.status(id);
    }
}
