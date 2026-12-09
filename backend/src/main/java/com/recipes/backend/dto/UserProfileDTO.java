package com.recipes.backend.dto;

public record UserProfileDTO(
        Long id,
        String username,
        String profileImage,
        String region,
        String bio,
        int recipeCount
) {}