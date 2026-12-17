package com.recipes.backend.dto;

import jakarta.validation.constraints.Size;

//sva polja su opciona
public record RecipeOriginDTO(
        @Size(max = 255, message = "Država može imati najviše 255 karaktera")
        String country,

        @Size(max = 255, message = "Region može imati najviše 255 karaktera")
        String region,

        @Size(max = 255, message = "Grad može imati najviše 255 karaktera")
        String city
) {}