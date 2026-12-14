package com.recipes.backend.service;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeRating;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.repository.RecipeRepository;
import com.recipes.backend.specification.RecipeSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository){
        this.recipeRepository=recipeRepository;
    }


    public Page<RecipeSummaryDTO> searchRecipes(String name, Long mealTypeId, Long dishTypeId, Long dietTypeId,
                                                Integer minPreparationTime, Integer maxPreparationTime,
                                                List<Long> allergenIds, List<Long> availableIngredientIds,
                                                int page, int size){
        Specification<Recipe> specification=Specification.where(RecipeSpecifications.hasName(name))
                .and(RecipeSpecifications.hasMealType(mealTypeId))
                .and(RecipeSpecifications.hasDishType(dishTypeId))
                .and(RecipeSpecifications.hasDietType(dietTypeId))
                .and(RecipeSpecifications.hasMinPreparationTime(minPreparationTime))
                .and(RecipeSpecifications.hasMaxPreparationTime(maxPreparationTime))
                .and(RecipeSpecifications.excludeAllergens(allergenIds))
                .and(RecipeSpecifications.hasAvailableIngredients(availableIngredientIds));;

        Pageable pageable=PageRequest.of(page,size);
        Page<Recipe> recipes=recipeRepository.findAll(specification,pageable);
        return recipes.map(RecipeSummaryDTO::new);
    }

    public Page<RecipeSummaryDTO> getRecipesByAuthor(Long authorId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return recipeRepository.findByAuthorId(authorId, pageable).map(RecipeSummaryDTO::new);
    }

}
