package com.hcltraining.api.repository;

import com.hcltraining.api.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

// Spring Data implements this interface and binds method parameters as query values.
public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Integer> {
    // ID order matches the append order used by the console, even for backdated entries.
    List<LedgerEntry> findByAccountIdOrderByIdAsc(Integer accountId);
    Optional<LedgerEntry> findByIdAndAccountHouseholdId(Integer id, Integer householdId);

    @Query("""
            select e from LedgerEntry e where e.account.household.id = :household
            and (:account is null or e.account.id = :account)
            and (:start is null or e.date >= :start)
            and (:end is null or e.date < :end)
            """)
    Page<LedgerEntry> history(Integer household, Integer account, LocalDate start, LocalDate end, Pageable page);

    @Query("""
            select coalesce(sum(case when e.type = 'INCOME' then e.amount else -e.amount end), 0)
            from LedgerEntry e where e.account.id = :account
            """)
    BigDecimal net(Integer account);

    @Query("""
            select coalesce(sum(e.amount), 0) from LedgerEntry e
            where e.account.household.id = :household and e.category.id = :category
            and e.type = 'EXPENSE' and e.date >= :start and e.date < :end
            """)
    BigDecimal spent(Integer household, Integer category, LocalDate start, LocalDate end);
}
