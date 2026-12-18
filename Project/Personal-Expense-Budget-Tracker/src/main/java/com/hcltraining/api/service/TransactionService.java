package com.hcltraining.api.service;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.entity.LedgerEntry;
import com.hcltraining.api.exception.ApiFailure;
import com.hcltraining.api.repository.LedgerEntryRepository;
import java.time.YearMonth;
import java.util.Objects;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class TransactionService {
    private final LedgerEntryRepository ledger;
    private final AccountService accounts;
    private final CategoryService categories;
    private final HouseholdAccess access;

    public TransactionService(LedgerEntryRepository ledger, AccountService accounts,
                              CategoryService categories, HouseholdAccess access) {
        this.ledger = ledger;
        this.accounts = accounts;
        this.categories = categories;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public Results<TransactionResponse> list(Integer accountId, YearMonth month, Pageable page) {
        // An exclusive end date also handles February and year boundaries.
        var start = month == null ? null : month.atDay(1);
        var end = start == null ? null : start.plusMonths(1);
        var history = ledger.history(access.current(), accountId, start, end, page);
        return Results.from(history.map(TransactionResponse::from));
    }

    public TransactionResponse get(int id) {
        return TransactionResponse.from(require(id, access.current()));
    }

    private LedgerEntry require(int id, int household) {
        return ledger.findByIdAndAccountHouseholdId(id, household)
                .orElseThrow(() -> ApiFailure.missing("Transaction"));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponse create(TransactionRequest input) {
        var account = accounts.lock(input.accountId(), access.current());
        var entry = new LedgerEntry(account, categories.require(input.categoryId()), input.type(),
                input.amount(), input.date(), Objects.toString(input.description(), ""));
        var balance = account.getOpeningBalance().add(ledger.net(account.getId()));
        if (balance.add(entry.signedAmount()).signum() < 0) {
            throw ApiFailure.conflict("Insufficient funds.");
        }
        return TransactionResponse.from(ledger.save(entry));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TransactionResponse update(int id, TransactionRequest input) {
        int household = access.current();
        var account = accounts.lock(input.accountId(), household);
        var entry = require(id, household);
        if (!entry.getAccount().getId().equals(input.accountId())) {
            throw ApiFailure.conflict("A transaction cannot move between accounts.");
        }
        var entries = ledger.findByAccountIdOrderByIdAsc(input.accountId());
        // JPA gives the same managed object in the list. A failed check rolls back the update.
        entry.revise(categories.require(input.categoryId()), input.type(), input.amount(),
                input.date(), Objects.toString(input.description(), ""));
        AccountService.checkBalance(account.getOpeningBalance(), entries);
        return TransactionResponse.from(entry);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void delete(int id) {
        int household = access.current();
        int accountId = require(id, household).getAccount().getId();
        var account = accounts.lock(accountId, household);
        var remaining = ledger.findByAccountIdOrderByIdAsc(accountId).stream()
                .filter(e -> e.getId() != id).toList();
        AccountService.checkBalance(account.getOpeningBalance(), remaining);
        ledger.deleteById(id);
    }
}
