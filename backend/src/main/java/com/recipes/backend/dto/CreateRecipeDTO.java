package com.recipes.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateRecipeDTO(
        @NotBlank(message = "Naziv je obavezan")
        @Size(max = 255, message = "Naziv može imati najviše 255 karaktera")
        String name,

        @NotNull(message = "Tip obroka je obavezan")
        Long mealTypeId,

        @NotNull(message = "Tip jela je obavezan")
        Long dishTypeId,

        @NotNull(message = "Tip ishrane je obavezan")
        Long dietTypeId,

        @NotNull(message = "Broj porcija je obavezan")
        @Positive(message = "Broj porcija mora biti pozitivan")
        Integer servings,

        @NotNull(message = "Vreme pripreme je obavezno")
        @Positive(message = "Vreme pripreme mora biti pozitivno")
        Integer preparationTime,

        @Valid
        List<RecipeIngredientDTO> ingredients
) {}