package com.recipes.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordDTO(
        @NotBlank(message = "Mejl je obavezan")
        @Email(message = "Mejl nije ispravan")
        String email
) {}