package com.recipes.backend.repository;

import com.recipes.backend.domain.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe,Long> {
    @EntityGraph(attributePaths = {"author","mealType","dishType","dietType","ingredients.ingredient","ingredients.ingredient.allergens","ratings"})
    Page<Recipe> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"author","mealType","dishType","dietType","ingredients.ingredient","ingredients.ingredient.allergens","ratings"})
    List<Recipe> findAll();

}
