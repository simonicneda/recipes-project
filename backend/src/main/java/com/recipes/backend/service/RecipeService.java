package com.recipes.backend.service;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeRating;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.repository.RecipeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository){
        this.recipeRepository=recipeRepository;
    }

    public List<RecipeSummaryDTO> searchRecipeByName(String name){
        String searchText= name==null ? "" : name.trim();
        List<Recipe> recipes;

        if(searchText.isEmpty()){
            recipes=recipeRepository.findAll();
        }else{
            recipes=recipeRepository.findByNameContainingIgnoreCase(searchText);
        }

        return recipes.stream().map(this::convertToDTO).collect(Collectors.toList());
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
