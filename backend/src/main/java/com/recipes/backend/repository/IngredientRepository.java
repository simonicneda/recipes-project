package com.recipes.backend.repository;

import com.recipes.backend.domain.Ingredient;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    @EntityGraph(attributePaths = {"category", "allergens"})
    List<Ingredient> findDistinctByNameContainingIgnoreCaseOrderByNameAscIdAsc(String name);

    Optional<Ingredient> findByName(String name);
    Optional<Ingredient> findFirstByNameIgnoreCase(String name);
}