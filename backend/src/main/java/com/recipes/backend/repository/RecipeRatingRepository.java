package com.recipes.backend.repository;

import com.recipes.backend.domain.RecipeRating;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRatingRepository extends JpaRepository<RecipeRating, Long> {
    void deleteByRecipeId(Long recipeId);
}