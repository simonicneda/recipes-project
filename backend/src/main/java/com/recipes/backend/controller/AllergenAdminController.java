package com.recipes.backend.controller;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.service.AllergenAdminService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/admin")
public class AllergenAdminController {

    private final AllergenAdminService allergenAdminService;

    public AllergenAdminController(AllergenAdminService allergenAdminService) {
        this.allergenAdminService = allergenAdminService;
    }

    @PostMapping("/allergens")
    @ResponseStatus(HttpStatus.CREATED)
    public Allergen createAllergen(@Valid @RequestBody NameRequest request) {
        return allergenAdminService.createAllergen(request.name());
    }

    @PutMapping("/allergens/{id}")
    public Allergen renameAllergen(@PathVariable Long id,
                                   @Valid @RequestBody NameRequest request) {
        return allergenAdminService.renameAllergen(id, request.name());
    }

    @DeleteMapping("/allergens/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAllergen(@PathVariable Long id) {
        allergenAdminService.deleteAllergen(id);
    }

    @PutMapping("/ingredients/{id}/allergens")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void replaceIngredientAllergens(
            @PathVariable Long id,
            @Valid @RequestBody IngredientAllergensRequest request) {
        allergenAdminService.replaceIngredientAllergens(id, request.allergenIds());
    }

    public record NameRequest(@NotBlank @Size(max = 255) String name) {}

    public record IngredientAllergensRequest(
            @NotNull Set<@NotNull @Positive Long> allergenIds
    ) {}
}