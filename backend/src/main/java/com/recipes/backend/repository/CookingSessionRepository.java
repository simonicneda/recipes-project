package com.recipes.backend.repository;

import com.recipes.backend.domain.CookingSession;
import com.recipes.backend.domain.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CookingSessionRepository extends JpaRepository<CookingSession, Long> {

    void deleteByRecipeId(Long recipeId);

    @Query(value = """
            SELECT r FROM CookingSession c JOIN c.recipe r
            WHERE c.user.id = :userId
            GROUP BY r
            ORDER BY MAX(c.startedAt) DESC
            """,countQuery = "SELECT COUNT(DISTINCT c.recipe.id) FROM CookingSession c WHERE c.user.id = :userId")
    Page<Recipe> findRecentlyCookedByUserId(@Param("userId") Long userId, Pageable pageable);
}