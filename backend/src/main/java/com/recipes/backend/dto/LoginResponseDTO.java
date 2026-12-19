package com.recipes.backend.dto;

import com.recipes.backend.domain.Role;

public record LoginResponseDTO(
        String token,
        String refreshToken,
        Long id,
        String username,
        Role role
) {}