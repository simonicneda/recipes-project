package com.recipes.backend.repository;

import com.recipes.backend.domain.Recipe;
import com.recipes.backend.dto.PopularRecipeDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe,Long> , JpaSpecificationExecutor<Recipe> {
    @EntityGraph(attributePaths = {"author","mealType","dishType","dietType","ingredients.ingredient","ingredients.ingredient.allergens","ratings"})
    Page<Recipe> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @EntityGraph(attributePaths = {"author","mealType","dishType","dietType","ingredients.ingredient","ingredients.ingredient.allergens","ratings"})
    Page<Recipe> findAll(Specification<Recipe> specification, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"author","mealType","dishType","dietType","ingredients.ingredient","ingredients.ingredient.allergens","ratings"})
    List<Recipe> findAll();

    @EntityGraph(attributePaths = {"author","mealType","dishType","dietType",
            "ingredients.ingredient","ingredients.ingredient.allergens","ratings"})
    Page<Recipe> findByAuthorId(Long authorId, Pageable pageable);
    long countByAuthorId(Long authorId);

    @EntityGraph(attributePaths = {"author","mealType","dishType","dietType","ingredients.ingredient","ingredients.ingredient.allergens","ratings"})
    Page<Recipe> findTop10ByOrderByCreatedAtDesc(Pageable pageable);

    @Query(value = """
        SELECT new com.recipes.backend.dto.PopularRecipeDTO(
            r.id,AVG(rr.value),COUNT(rr.id))
        FROM Recipe r JOIN r.ratings rr
        WHERE rr.createdAt >= :since
        GROUP BY r.id
        ORDER BY AVG(rr.value) DESC, COUNT(rr.id) DESC
        """, countQuery = """
        SELECT COUNT(DISTINCT r.id)
        FROM Recipe r
        JOIN r.ratings rr
        WHERE rr.createdAt >= :since
        """)
    Page<PopularRecipeDTO> findPopularRecipes(@Param("since") LocalDateTime since, Pageable pageable);

    @EntityGraph(attributePaths = {"author", "mealType", "dishType", "dietType", "ingredients.ingredient", "ingredients.ingredient.allergens", "ratings"})
    List<Recipe> findAllByIdIn(List<Long> ids);

    @Modifying
    @Query("UPDATE Recipe r SET r.originalRecipe = null WHERE r.originalRecipe.id = :id")
    void removeOriginalLink(@Param("id") Long id);

    Page<Recipe> findByOriginalRecipeId(Long originalRecipeId, Pageable pageable);
}
