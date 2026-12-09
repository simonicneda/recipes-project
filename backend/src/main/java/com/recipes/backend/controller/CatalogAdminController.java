package com.recipes.backend.controller;

import com.recipes.backend.domain.IngredientCategory;
import com.recipes.backend.domain.RecipeType;
import com.recipes.backend.domain.RecipeTypeCategory;
import com.recipes.backend.service.CatalogAdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class CatalogAdminController {

    private final CatalogAdminService catalogAdminService;

    public CatalogAdminController(CatalogAdminService catalogAdminService) {
        this.catalogAdminService = catalogAdminService;
    }

    @PostMapping("/recipe-types")
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeType createRecipeType(@Valid @RequestBody CreateRecipeTypeRequest request) {
        return catalogAdminService.createRecipeType(request.name(), request.category());
    }

    @PutMapping("/recipe-types/{id}")
    public RecipeType renameRecipeType(@PathVariable Long id,
                                       @Valid @RequestBody NameRequest request) {
        return catalogAdminService.renameRecipeType(id, request.name());
    }

    @DeleteMapping("/recipe-types/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipeType(@PathVariable Long id) {
        catalogAdminService.deleteRecipeType(id);
    }

    @PostMapping("/ingredient-categories")
    @ResponseStatus(HttpStatus.CREATED)
    public IngredientCategory createIngredientCategory(@Valid @RequestBody NameRequest request) {
        return catalogAdminService.createIngredientCategory(request.name());
    }

    @PutMapping("/ingredient-categories/{id}")
    public IngredientCategory renameIngredientCategory(@PathVariable Long id,
                                                       @Valid @RequestBody NameRequest request) {
        return catalogAdminService.renameIngredientCategory(id, request.name());
    }

    @DeleteMapping("/ingredient-categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIngredientCategory(@PathVariable Long id) {
        catalogAdminService.deleteIngredientCategory(id);
    }

    public record CreateRecipeTypeRequest(
            @NotBlank @Size(max = 255) String name,
            @NotNull RecipeTypeCategory category
    ) {}

    public record NameRequest(@NotBlank @Size(max = 255) String name) {}
}
