package com.recipes.backend.dto;

import com.recipes.backend.domain.Role;

public record AdminUserDTO(
        Long id,
        String username,
        String email,
        Role role,
        boolean enabled
) {}