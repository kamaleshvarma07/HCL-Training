package com.hcltraining.api.service;

import com.hcltraining.api.dto.ApiDtos.*;
import com.hcltraining.api.entity.*;
import com.hcltraining.api.exception.ApiFailure;
import com.hcltraining.api.repository.*;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final HouseholdRepository households;
    private final LedgerEntryRepository ledger;
    private final HouseholdAccess access;

    public AccountService(AccountRepository accounts, HouseholdRepository households,
                          LedgerEntryRepository ledger, HouseholdAccess access) {
        this.accounts = accounts;
        this.households = households;
        this.ledger = ledger;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public Results<AccountResponse> list(Pageable page) {
        return Results.from(accounts.findByHouseholdId(access.current(), page).map(this::response));
    }

    public AccountResponse get(int id) {
        var account = accounts.findByIdAndHouseholdId(id, access.current())
                .orElseThrow(() -> ApiFailure.missing("Account"));
        return response(account);
    }

    private AccountResponse response(Account account) {
        return AccountResponse.from(account, ledger.net(account.getId()));
    }

    @Transactional
    public AccountResponse create(AccountRequest input) {
        var household = households.getReferenceById(access.current());
        var account = new Account(household, input.name().strip(), input.type(), input.openingBalance());
        return AccountResponse.from(accounts.save(account), BigDecimal.ZERO);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public AccountResponse update(int id, AccountRequest input) {
        var account = lock(id, access.current());
        checkBalance(input.openingBalance(), ledger.findByAccountIdOrderByIdAsc(id));
        account.revise(input.name().strip(), input.type(), input.openingBalance());
        return response(account);
    }

    @Transactional
    public void delete(int id) {
        // MySQL RESTRICT rejects removal of accounts still referenced by transactions or rules.
        accounts.delete(lock(id, access.current()));
    }

    Account lock(int id, int household) {
        return accounts.findLockedByIdAndHouseholdId(id, household)
                .orElseThrow(() -> ApiFailure.missing("Account"));
    }

    static void checkBalance(BigDecimal opening, List<LedgerEntry> entries) {
        // A later deposit cannot cover an earlier shortfall. Replay in insertion order like FinanceService.
        BigDecimal balance = opening;
        for (var entry : entries) {
            balance = balance.add(entry.signedAmount());
            if (balance.signum() < 0) throw ApiFailure.conflict("Insufficient funds in account history.");
        }
    }
}
