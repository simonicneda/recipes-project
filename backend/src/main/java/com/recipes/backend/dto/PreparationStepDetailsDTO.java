package com.recipes.backend.dto;

import com.recipes.backend.domain.PreparationStep;
import com.recipes.backend.domain.PreparationType;

import java.util.List;

public record PreparationStepDetailsDTO(
        Integer stepNumber,
        String title,
        String description,
        PreparationType preparationType,
        Integer duration,
        List<String> photos
) {
    public PreparationStepDetailsDTO(PreparationStep step) {
        this(step.getStepNumber(), step.getTitle(), step.getDescription(),
                step.getPreparationType(), step.getDuration(), List.copyOf(step.getPhotos()));
    }
}