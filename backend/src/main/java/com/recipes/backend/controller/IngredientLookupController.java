package com.recipes.backend.controller;

import com.recipes.backend.dto.IngredientLookupDTO;
import com.recipes.backend.service.IngredientLookupService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/catalog/ingredients")
public class IngredientLookupController {

    private final IngredientLookupService ingredientLookupService;

    public IngredientLookupController(IngredientLookupService ingredientLookupService) {
        this.ingredientLookupService = ingredientLookupService;
    }

    @GetMapping
    public List<IngredientLookupDTO> searchIngredients(
            @RequestParam(name = "name", defaultValue = "") String name) {
        return ingredientLookupService.searchIngredients(name);
    }
}