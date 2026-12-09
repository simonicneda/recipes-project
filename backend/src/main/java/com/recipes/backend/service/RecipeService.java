package com.recipes.backend.service;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeRating;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.repository.RecipeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository){
        this.recipeRepository=recipeRepository;
    }

    public Page<RecipeSummaryDTO> searchRecipeByName(String name, int page, int size){
        Pageable pageable= PageRequest.of(page,size);
        String searchText= name==null ? "" : name.trim();
        Page<Recipe> recipes;

        if(searchText.isEmpty()){
            recipes=recipeRepository.findAll(pageable);
        }else{
            recipes=recipeRepository.findByNameContainingIgnoreCase(searchText,pageable);
        }

        return recipes.map(this::convertToDTO);
    }

    private RecipeSummaryDTO convertToDTO(Recipe recipe){
        List<String> allergens=recipe.getIngredients().stream().flatMap(
                recipeIngredient -> recipeIngredient.getIngredient().getAllergens().stream())
                .map(Allergen::getName).distinct().collect(Collectors.toList());
        double averageRating=recipe.getRatings().stream().mapToInt(RecipeRating::getValue).average().orElse(0.0);

        return new RecipeSummaryDTO(recipe.getId(),recipe.getName(),recipe.getAuthor().getUsername(),
                recipe.getMealType()!=null ? recipe.getMealType().getName() : null,
                recipe.getDishType()!=null ? recipe.getDishType().getName() : null,
                recipe.getDietType()!=null ? recipe.getDietType().getName() : null,
                recipe.getServings(),recipe.getPreparationTime(),recipe.getMainPhoto(),allergens,
                averageRating,recipe.getRatings().size());

    }

}
