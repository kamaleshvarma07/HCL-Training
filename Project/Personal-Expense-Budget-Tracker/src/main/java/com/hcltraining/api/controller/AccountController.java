package com.hcltraining.api.controller;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

// Spring converts request JSON to DTOs and serializes only the response records.
@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List accounts with calculated ledger balances")
    public Results<AccountResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(PageRequest.of(page, size, Sort.by("id")));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read one household account")
    public AccountResponse get(@PathVariable @Positive int id) {
        return service.get(id);
    }

    // @Valid checks the request before the service runs. Location points to the new resource.
    @PostMapping
    @Operation(summary = "Open a bank, cash or card account")
    @ApiResponse(responseCode = "201", description = "Created", useReturnTypeSchema = true)
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountRequest input) {
        var saved = service.create(input);
        return ResponseEntity.created(URI.create("/api/v1/accounts/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace account details and recheck the ledger")
    public AccountResponse update(@PathVariable @Positive int id, @Valid @RequestBody AccountRequest input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove an unreferenced account")
    public void delete(@PathVariable @Positive int id) {
        service.delete(id);
    }
}
