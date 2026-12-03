
package com.hcltraining.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.hcltraining.exception.InvalidTransactionAmountException;

public class Transaction extends BaseEntity {

    private int accountId;
    private String type;
    private String category;
    private BigDecimal amount;
    private LocalDate date;
    private String description;

    public Transaction(int id, int accountId, String type,
                       String category, BigDecimal amount,
                       LocalDate date, String description) {
        super(id);
        this.accountId = accountId;
        this.type = type;
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Transaction category is required.");
        }
        this.category = category;
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionAmountException(
                    "Transaction amount must be greater than zero.");
        }
        this.amount = amount;
        if (date == null) {
            throw new IllegalArgumentException("Transaction date is required.");
        }
        this.date = date;
        this.description = description;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }
}
