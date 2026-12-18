package com.hcltraining.api.repository;

import com.hcltraining.api.entity.Household;
import org.springframework.data.jpa.repository.JpaRepository;


// Spring Data implements this interface and binds method parameters as query values.
public interface HouseholdRepository extends JpaRepository<Household, Integer> {

}
