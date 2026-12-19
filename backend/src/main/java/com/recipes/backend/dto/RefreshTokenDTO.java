package com.recipes.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenDTO(
        @NotBlank(message = "Refresh token je obavezan")
        String refreshToken
) {}