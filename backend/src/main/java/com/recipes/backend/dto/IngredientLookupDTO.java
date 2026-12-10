package com.recipes.backend.dto;

import com.recipes.backend.domain.MeasurementUnit;

import java.util.List;

public record IngredientLookupDTO(
        Long id,
        String name,
        Long categoryId,
        String category,
        MeasurementUnit unit,
        String type,
        List<Long> allergenIds
) {}