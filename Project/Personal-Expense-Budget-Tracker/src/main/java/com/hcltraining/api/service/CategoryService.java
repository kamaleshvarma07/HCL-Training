package com.hcltraining.api.service;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.entity.Category;
import com.hcltraining.api.exception.ApiFailure;
import com.hcltraining.api.repository.CategoryRepository;
import java.util.Locale;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final HouseholdAccess access;

    public CategoryService(CategoryRepository categories, HouseholdAccess access) {
        this.categories = categories;
        this.access = access;
    }

    public Results<CategoryResponse> list(Pageable page) {
        access.current();
        return Results.from(categories.findAll(page).map(CategoryResponse::from));
    }

    public CategoryResponse get(int id) {
        access.current();
        return CategoryResponse.from(require(id));
    }

    Category require(int id) {
        return categories.findById(id).orElseThrow(() -> ApiFailure.missing("Category"));
    }

    // Every household sees this catalogue. Only a trusted administrator may change it.
    @Transactional
    public CategoryResponse create(CategoryRequest input) {
        access.requireAdmin();
        String key = input.key().strip().toLowerCase(Locale.ROOT);
        if (categories.existsByKey(key)) throw ApiFailure.conflict("Category already exists.");
        return CategoryResponse.from(categories.save(new Category(key)));
    }

    @Transactional
    public CategoryResponse update(int id, CategoryRequest input) {
        access.requireAdmin();
        var category = require(id);
        category.rename(input.key().strip().toLowerCase(Locale.ROOT));
        return CategoryResponse.from(category);
    }

    @Transactional
    public void delete(int id) {
        access.requireAdmin();
        categories.delete(require(id));
    }
}
