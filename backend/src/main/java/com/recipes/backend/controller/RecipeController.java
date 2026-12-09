package com.recipes.backend.controller;

import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.service.RecipeService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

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
    public Page<RecipeSummaryDTO> searchRecipes(@RequestParam(defaultValue = "")String name, @RequestParam(defaultValue = "0")int page, @RequestParam(defaultValue = "10")int size){
        if(page<0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Page must be 0 or greater.");
        }
        if(size<1 || size>100){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Page must be between 1 and 100.");
        }

        return recipeService.searchRecipeByName(name,page,size);
    }
}
