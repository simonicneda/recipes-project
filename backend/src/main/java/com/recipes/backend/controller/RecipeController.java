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
    public Page<RecipeSummaryDTO> searchRecipes(@RequestParam(defaultValue = "")String name, @RequestParam(required = false) Long mealTypeId,
                                                @RequestParam(required = false) Long dishTypeId, @RequestParam(required = false) Long dietTypeId,
                                                @RequestParam(required = false) Integer minPreparationTime, @RequestParam(required = false) Integer maxPreparationTime,
                                                @RequestParam(defaultValue = "0")int page, @RequestParam(defaultValue = "10")int size){
        if(page<0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Page must be 0 or greater.");
        }
        if(size<1 || size>100){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Page must be between 1 and 100.");
        }

        if (minPreparationTime != null && minPreparationTime < 0 || maxPreparationTime != null && maxPreparationTime < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Preparation time cannot be negative.");
        }

        if (minPreparationTime != null && maxPreparationTime != null && minPreparationTime > maxPreparationTime) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum preparation time cannot exceed maximum.");
        }

        //return recipeService.searchRecipeByName(name,page,size);
        return recipeService.searchRecipes(name,mealTypeId,dishTypeId,dietTypeId,minPreparationTime,maxPreparationTime,page,size);
    }
}
