package com.recipes.backend.dto;

import com.recipes.backend.domain.Role;

public record LoginResponseDTO(
        Long id,
        String username,
        Role role
) {}