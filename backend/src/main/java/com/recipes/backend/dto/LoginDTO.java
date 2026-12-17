package com.recipes.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(
        @NotBlank(message = "Korisničko ime ili mejl je obavezan")
        String username,

        @NotBlank(message = "Lozinka je obavezna")
        String password
) {}