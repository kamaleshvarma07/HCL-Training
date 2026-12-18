package com.hcltraining.api.repository;

import com.hcltraining.api.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.Optional;

// Spring Data implements this interface and binds method parameters as query values.
public interface BudgetRepository extends JpaRepository<Budget, Integer> {
    Page<Budget> findByHouseholdId(Integer householdId, Pageable page);
    Page<Budget> findByHouseholdIdAndMonth(Integer householdId, LocalDate month, Pageable page);
    Optional<Budget> findByIdAndHouseholdId(Integer id, Integer householdId);
    boolean existsByHouseholdIdAndCategoryIdAndMonth(Integer householdId, Integer categoryId, LocalDate month);
}
