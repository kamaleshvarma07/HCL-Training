package com.hcltraining.api.service;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.entity.Budget;
import com.hcltraining.api.exception.ApiFailure;
import com.hcltraining.api.repository.*;
import java.time.YearMonth;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BudgetService {
    private final BudgetRepository budgets;
    private final HouseholdRepository households;
    private final CategoryService categories;
    private final LedgerEntryRepository ledger;
    private final HouseholdAccess access;

    public BudgetService(BudgetRepository budgets, HouseholdRepository households,
                         CategoryService categories, LedgerEntryRepository ledger, HouseholdAccess access) {
        this.budgets = budgets;
        this.households = households;
        this.categories = categories;
        this.ledger = ledger;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public Results<BudgetResponse> list(YearMonth month, Pageable page) {
        int household = access.current();
        var rows = month == null ? budgets.findByHouseholdId(household, page)
                : budgets.findByHouseholdIdAndMonth(household, month.atDay(1), page);
        return Results.from(rows.map(this::response));
    }

    public BudgetResponse get(int id) {
        return response(require(id));
    }

    private Budget require(int id) {
        return budgets.findByIdAndHouseholdId(id, access.current())
                .orElseThrow(() -> ApiFailure.missing("Budget"));
    }

    private BudgetResponse response(Budget b) {
        var spent = ledger.spent(b.getHousehold().getId(), b.getCategory().getId(),
                b.getMonth(), b.getMonth().plusMonths(1));
        return BudgetResponse.from(b, spent);
    }

    @Transactional
    public BudgetResponse create(BudgetRequest input) {
        int household = access.current();
        var first = YearMonth.parse(input.month()).atDay(1);
        if (budgets.existsByHouseholdIdAndCategoryIdAndMonth(household, input.categoryId(), first)) {
            throw ApiFailure.conflict("Budget already exists. Update its limit using PUT.");
        }
        var budget = new Budget(households.getReferenceById(household),
                categories.require(input.categoryId()), first, input.limit());
        return response(budgets.save(budget));
    }

    @Transactional
    public BudgetResponse update(int id, BudgetRequest input) {
        var budget = require(id);
        // Preserve the identity of the month/category pair referenced by historical alerts.
        if (!budget.getCategory().getId().equals(input.categoryId())
                || !YearMonth.from(budget.getMonth()).toString().equals(input.month())) {
            throw ApiFailure.conflict("Only the limit can change on an existing budget.");
        }
        budget.changeLimit(input.limit());
        return response(budget);
    }

    @Transactional
    public void delete(int id) {
        budgets.delete(require(id));
    }
}
