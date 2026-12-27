package com.recipes.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record ActivationDTO(
        @NotBlank(message = "Token je obavezan")
        String token
) {}