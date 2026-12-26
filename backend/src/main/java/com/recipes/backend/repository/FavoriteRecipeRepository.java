package com.recipes.backend.repository;

import com.recipes.backend.domain.FavoriteRecipe;
import com.recipes.backend.domain.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FavoriteRecipeRepository extends JpaRepository<FavoriteRecipe, Long> {

    boolean existsByUserIdAndRecipeId(Long userId, Long recipeId);

    void deleteByUserIdAndRecipeId(Long userId, Long recipeId);

    void deleteByRecipeId(Long recipeId);

    @Query(value = "SELECT f.recipe FROM FavoriteRecipe f WHERE f.user.id = :userId ORDER BY f.createdAt DESC",
            countQuery = "SELECT COUNT(f) FROM FavoriteRecipe f WHERE f.user.id = :userId")
    Page<Recipe> findRecipesByUserId(@Param("userId") Long userId, Pageable pageable);
}