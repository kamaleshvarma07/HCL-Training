package com.hcltraining.api.controller;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import java.time.YearMonth;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

// Spring converts request JSON to DTOs and serializes only the response records.
@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Browse household history by month, account and sort order")
    public Results<TransactionResponse> list(
            @RequestParam(required = false) @Positive Integer accountId,
            @RequestParam(defaultValue = "date") @Pattern(regexp = "date|id|amount") String sort,
            @RequestParam(defaultValue = "desc") @Pattern(regexp = "asc|desc") String direction,
            @RequestParam(required = false) @DateTimeFormat(pattern = "uuuu-MM") YearMonth month,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        // Allow only known sort fields. The ID breaks ties for stable page boundaries.
        var order = Sort.Direction.fromString(direction);
        var by = Sort.by(order, sort);
        if (!sort.equals("id")) by = by.and(Sort.by(order, "id"));
        return service.list(accountId, month, PageRequest.of(page, size, by));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read a household transaction")
    public TransactionResponse get(@PathVariable @Positive int id) {
        return service.get(id);
    }

    // @Valid checks the request before the service runs. Location points to the new resource.
    @PostMapping
    @Operation(summary = "Record income or an expense")
    @ApiResponse(responseCode = "201", description = "Created", useReturnTypeSchema = true)
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest input) {
        var saved = service.create(input);
        return ResponseEntity.created(URI.create("/api/v1/transactions/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a transaction without moving it")
    public TransactionResponse update(@PathVariable @Positive int id, @Valid @RequestBody TransactionRequest input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove an entry if the remaining ledger stays solvent")
    public void delete(@PathVariable @Positive int id) {
        service.delete(id);
    }
}
