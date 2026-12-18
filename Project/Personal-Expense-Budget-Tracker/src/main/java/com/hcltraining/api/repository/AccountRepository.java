package com.hcltraining.api.repository;

import com.hcltraining.api.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

// Spring Data implements this interface and binds method parameters as query values.
public interface AccountRepository extends JpaRepository<Account, Integer> {
    Page<Account> findByHouseholdId(Integer householdId, Pageable page);
    Optional<Account> findByIdAndHouseholdId(Integer id, Integer householdId);

    // Serialize changes to one account before reading its ledger.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findLockedByIdAndHouseholdId(Integer id, Integer householdId);
}
