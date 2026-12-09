package com.recipes.backend.controller;

import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.service.RecipeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin
public class RecipeController {
    private final RecipeService recipeService;

    public RecipeController(RecipeService recipeService){
        this.recipeService=recipeService;
    }
    @GetMapping("/search")
    public List<RecipeSummaryDTO> searchRecipes(@RequestParam(defaultValue = "")String name){
        return recipeService.searchRecipeByName(name);
    }
}
