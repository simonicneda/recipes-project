package com.recipes.backend.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileDTO(
        String profileImage,
        String region,
        @Size(max = 500, message = "Biografija može imati najviše 500 karaktera")
        String bio
) {}