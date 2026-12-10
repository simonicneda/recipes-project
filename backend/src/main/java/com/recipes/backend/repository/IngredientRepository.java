package com.recipes.backend.repository;

import com.recipes.backend.domain.Ingredient;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    @EntityGraph(attributePaths = {"category", "allergens"})
    List<Ingredient> findDistinctByNameContainingIgnoreCaseOrderByNameAscIdAsc(String name);
}