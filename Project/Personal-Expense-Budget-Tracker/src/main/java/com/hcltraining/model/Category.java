package com.hcltraining.model;

import java.util.Locale;

/** Canonical identity for a spending category across ledgers and budgets. */
public record Category(String key) {
    public Category {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Category is required.");
        }
        key = key.trim().toLowerCase(Locale.ROOT);
    }
}
