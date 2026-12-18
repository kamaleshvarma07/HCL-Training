package com.hcltraining.api.controller;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.service.CategoryService;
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
@RequestMapping("/api/v1/categories")
public class CategoryController {
    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List shared category keys")
    public Results<CategoryResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return service.list(PageRequest.of(page, size, Sort.by("id")));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read a category")
    public CategoryResponse get(@PathVariable @Positive int id) {
        return service.get(id);
    }

    // @Valid checks the request before the service runs. Location points to the new resource.
    @PostMapping
    @Operation(summary = "Create a global category (admin)")
    @ApiResponse(responseCode = "201", description = "Created", useReturnTypeSchema = true)
    public ResponseEntity<CategoryResponse> create(@Valid @RequestBody CategoryRequest input) {
        var saved = service.create(input);
        return ResponseEntity.created(URI.create("/api/v1/categories/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Rename a global category (admin)")
    public CategoryResponse update(@PathVariable @Positive int id, @Valid @RequestBody CategoryRequest input) {
        return service.update(id, input);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove an unused category (admin)")
    public void delete(@PathVariable @Positive int id) {
        service.delete(id);
    }
}
