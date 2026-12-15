package com.recipes.backend.dto;

public class PopularRecipeDTO {

    private Long recipeId;
    private Double averageRating;
    private Long ratingCount;

    public PopularRecipeDTO(Long recipeId, Double averageRating, Long ratingCount) {
        this.recipeId = recipeId;
        this.averageRating = averageRating;
        this.ratingCount = ratingCount;
    }

    public Long getRecipeId() {
        return recipeId;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public Long getRatingCount() {
        return ratingCount;
    }
}