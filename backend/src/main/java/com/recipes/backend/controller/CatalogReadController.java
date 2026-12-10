package com.recipes.backend.controller;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.IngredientCategory;
import com.recipes.backend.domain.RecipeType;
import com.recipes.backend.service.CatalogReadService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/catalog")
public class CatalogReadController {

    private final CatalogReadService catalogReadService;

    public CatalogReadController(CatalogReadService catalogReadService) {
        this.catalogReadService = catalogReadService;
    }

    @GetMapping("/recipe-types")
    public List<RecipeType> getRecipeTypes() {
        return catalogReadService.getRecipeTypes();
    }

    @GetMapping("/ingredient-categories")
    public List<IngredientCategory> getIngredientCategories() {
        return catalogReadService.getIngredientCategories();
    }

    @GetMapping("/allergens")
    public List<Allergen> getAllergens() {
        return catalogReadService.getAllergens();
    }
}