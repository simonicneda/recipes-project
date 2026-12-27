package com.recipes.backend.dto;

// odgovor za proveru u formi za registraciju
public record AvailabilityDTO(boolean usernameTaken, boolean emailTaken) {}