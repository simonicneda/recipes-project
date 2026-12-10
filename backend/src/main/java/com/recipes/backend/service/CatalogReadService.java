package com.recipes.backend.service;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.IngredientCategory;
import com.recipes.backend.domain.RecipeType;
import com.recipes.backend.repository.AllergenRepository;
import com.recipes.backend.repository.IngredientCategoryRepository;
import com.recipes.backend.repository.RecipeTypeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogReadService {

    private static final Sort BY_NAME = Sort.by("name", "id");

    private final RecipeTypeRepository recipeTypeRepository;
    private final IngredientCategoryRepository ingredientCategoryRepository;
    private final AllergenRepository allergenRepository;

    public CatalogReadService(RecipeTypeRepository recipeTypeRepository,
                              IngredientCategoryRepository ingredientCategoryRepository,
                              AllergenRepository allergenRepository) {
        this.recipeTypeRepository = recipeTypeRepository;
        this.ingredientCategoryRepository = ingredientCategoryRepository;
        this.allergenRepository = allergenRepository;
    }

    public List<RecipeType> getRecipeTypes() {
        return recipeTypeRepository.findAll(BY_NAME);
    }

    public List<IngredientCategory> getIngredientCategories() {
        return ingredientCategoryRepository.findAll(BY_NAME);
    }

    public List<Allergen> getAllergens() {
        return allergenRepository.findAll(BY_NAME);
    }
}