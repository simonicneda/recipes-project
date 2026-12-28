package com.recipes.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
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

        List<@Valid RecipeIngredientDTO> ingredients,

        @Size(max = 255, message = "Link ka videu može imati najviše 255 karaktera")
        @Pattern(regexp = "^$|^https?://.+", message = "Link ka videu mora početi sa http:// ili https://")
        String videoUrl,

        @Size(max = 5000, message = "Priča može imati najviše 5000 karaktera")
        String story,

        @Valid
        RecipeOriginDTO origin,

        List<@Valid PreparationStepDTO> steps,

        Long originalRecipeId,

        @Size(max = 2000, message = "Objašnjenje izmena može imati najviše 2000 karaktera")
        String changes

) {}