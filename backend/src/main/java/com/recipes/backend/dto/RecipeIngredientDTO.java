package com.recipes.backend.dto;

import com.recipes.backend.domain.MeasurementUnit;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RecipeIngredientDTO(
        @NotNull(message = "Namirnica je obavezna")
        Long ingredientId,

        //moze da izostane, npr. "so po ukusu"
        @Positive(message = "Količina mora biti pozitivna")
        BigDecimal quantity,

        //ako se ne posalje, uzima se jedinica namirnice iz baze
        MeasurementUnit unit
) {}