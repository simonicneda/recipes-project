package com.recipes.backend.repository;

import com.recipes.backend.domain.RecipeType;
import com.recipes.backend.domain.RecipeTypeCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecipeTypeRepository extends JpaRepository<RecipeType,Long> {
    List<RecipeType> findByCategory(RecipeTypeCategory category);

    boolean existsByCategoryAndNameIgnoreCase(RecipeTypeCategory category, String name);
}
