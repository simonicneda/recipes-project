package com.recipes.backend.dto;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.MeasurementUnit;
import com.recipes.backend.domain.RecipeIngredient;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public record RecipeIngredientDetailsDTO(
        Long ingredientId,
        String name,
        String type,
        BigDecimal quantity,
        MeasurementUnit unit,
        List<Long> allergenIds
) {
    public RecipeIngredientDetailsDTO(RecipeIngredient item) {
        this(
                item.getIngredient().getId(),
                item.getIngredient().getName(),
                // front ocekuje mala slova: generic ili branded
                item.getIngredient().getType().name().toLowerCase(Locale.ROOT),
                item.getQuantity(),
                item.getUnit(),
                // forma za izmenu iz njih racuna alergene
                item.getIngredient().getAllergens().stream().map(Allergen::getId).toList()
        );
    }
}