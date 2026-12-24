package com.recipes.backend.dto;

import com.recipes.backend.domain.PreparationType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PreparationStepDTO(
        @NotBlank(message = "Naslov koraka je obavezan")
        @Size(max = 255, message = "Naslov koraka može imati najviše 255 karaktera")
        String title,

        @NotBlank(message = "Opis koraka je obavezan")
        @Size(max = 5000, message = "Opis koraka može imati najviše 5000 karaktera")
        String description,

        @NotNull(message = "Tip pripreme je obavezan")
        PreparationType preparationType,

        @Positive(message = "Trajanje mora biti pozitivno")
        Integer duration,

        @PositiveOrZero(message = "Broj slika ne može biti negativan")
        Integer photoCount,

        List<String> existingPhotos
) {
    @AssertTrue(message = "Trajanje je obavezno za izabrani tip pripreme")
    public boolean isDurationValid() {
        return preparationType == null || !preparationType.requiresDuration() || duration != null;
    }
}