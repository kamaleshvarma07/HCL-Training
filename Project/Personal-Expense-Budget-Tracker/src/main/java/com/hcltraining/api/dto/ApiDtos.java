package com.hcltraining.api.dto;

import com.hcltraining.api.entity.*;
import com.hcltraining.service.BudgetThresholds;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.springframework.data.domain.Page;

// Request records whitelist writable fields. A client cannot submit a balance, ID or household.
public final class ApiDtos {
    private ApiDtos() { }

    // DECIMAL(12,2) leaves ten digits before the decimal point.
    public record AccountRequest(
            @NotBlank @Size(max = 100) String name,
            @NotNull @Pattern(regexp = "BANK|CARD|CASH") @Schema(example = "BANK") String type,
            @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal openingBalance) { }

    public record CategoryRequest(@NotBlank @Size(max = 80) String key) { }

    public record TransactionRequest(
            @NotNull @Positive Integer accountId,
            @NotNull @Positive Integer categoryId,
            @NotNull @Pattern(regexp = "INCOME|EXPENSE") @Schema(example = "EXPENSE") String type,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
            @NotNull LocalDate date,
            @Size(max = 255) String description) { }

    public record BudgetRequest(
            @NotNull @Positive Integer categoryId,
            @Schema(type = "string", example = "2026-12")
            @NotBlank @Pattern(regexp = "[1-9][0-9]{3}-(0[1-9]|1[0-2])") String month,
            @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal limit) { }

    // Map relationships to IDs so JSON never traverses lazy Hibernate objects.
    public record AccountResponse(Integer id, String name, String type,
                                  BigDecimal openingBalance, BigDecimal balance) {
        public static AccountResponse from(Account a, BigDecimal net) {
            return new AccountResponse(a.getId(), a.getName(), a.getType(),
                    a.getOpeningBalance(), a.getOpeningBalance().add(net));
        }
    }

    public record CategoryResponse(Integer id, String key) {
        public static CategoryResponse from(Category category) {
            return new CategoryResponse(category.getId(), category.getKey());
        }
    }

    public record TransactionResponse(Integer id, Integer accountId, Integer categoryId,
                                      String type, BigDecimal amount, LocalDate date, String description) {
        public static TransactionResponse from(LedgerEntry e) {
            return new TransactionResponse(e.getId(), e.getAccount().getId(), e.getCategory().getId(),
                    e.getType(), e.getAmount(), e.getDate(), e.getDescription());
        }
    }

    public record BudgetResponse(Integer id, Integer categoryId, String month, BigDecimal limit,
                                 BigDecimal spent, int currentThreshold) {
        public static BudgetResponse from(Budget b, BigDecimal spent) {
            int warning = BudgetThresholds.WARNING_PERCENT;
            // Compare exact values before rounding, including equality at both thresholds.
            BigDecimal warningAmount = b.getLimit().multiply(BigDecimal.valueOf(warning, 2));
            int threshold = spent.compareTo(b.getLimit()) >= 0 ? BudgetThresholds.LIMIT_PERCENT
                    : spent.compareTo(warningAmount) >= 0 ? warning : 0;
            return new BudgetResponse(b.getId(), b.getCategory().getId(), YearMonth.from(b.getMonth()).toString(),
                    b.getLimit(), spent, threshold);
        }
    }

    // Keep pagination JSON stable even when Spring Data changes its internal Page implementation.
    public record Results<T>(List<T> items, int page, int size, long totalElements, int totalPages) {
        public static <T> Results<T> from(Page<T> source) {
            return new Results<>(source.getContent(), source.getNumber(), source.getSize(),
                    source.getTotalElements(), source.getTotalPages());
        }
    }
}
