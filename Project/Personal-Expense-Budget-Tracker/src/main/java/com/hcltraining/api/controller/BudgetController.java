package com.hcltraining.api.controller;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.service.BudgetService;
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
@RequestMapping("/api/v1/budgets")
public class BudgetController {
    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List monthly budgets with spending and thresholds")
    public Results<BudgetResponse> list(
            @RequestParam(required = false) @DateTimeFormat(pattern = "uuuu-MM") YearMonth month,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(month, PageRequest.of(page, size, Sort.by("id")));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read a monthly limit and current spending")
    public BudgetResponse get(@PathVariable @Positive int id) {
        return service.get(id);
    }

    // @Valid checks the request before the service runs. Location points to the new resource.
    @PostMapping
    @Operation(summary = "Create a category limit for a month")
    @ApiResponse(responseCode = "201", description = "Created", useReturnTypeSchema = true)
    public ResponseEntity<BudgetResponse> create(@Valid @RequestBody BudgetRequest input) {
        var saved = service.create(input);
        return ResponseEntity.created(URI.create("/api/v1/budgets/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace the limit for the same category and month")
    public BudgetResponse update(@PathVariable @Positive int id, @Valid @RequestBody BudgetRequest input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove a budget and its associated alert records")
    public void delete(@PathVariable @Positive int id) {
        service.delete(id);
    }
}
