package com.hcltraining.api.repository;

import com.hcltraining.api.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;


// Spring Data implements this interface and binds method parameters as query values.
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    boolean existsByKey(String key);
}
