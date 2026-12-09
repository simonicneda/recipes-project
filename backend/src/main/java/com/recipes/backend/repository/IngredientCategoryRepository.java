package com.recipes.backend.repository;

import com.recipes.backend.domain.IngredientCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IngredientCategoryRepository extends JpaRepository<IngredientCategory, Long> {

    boolean existsByNameIgnoreCase(String name);
}