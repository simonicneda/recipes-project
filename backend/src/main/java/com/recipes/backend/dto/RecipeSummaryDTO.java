package com.recipes.backend.dto;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeRating;

import java.util.List;
import java.util.stream.Collectors;

public class RecipeSummaryDTO {

    private Long id;
    private String name;
    private String author;
    private String mealType;
    private String dishType;
    private String dietType;
    private Integer servings;
    private Integer preparationTime;
    private String mainPhoto;
    private List<String> allergens;
    private Double averageRating;
    private Integer ratingCount;

    public RecipeSummaryDTO(Long id, String name, String author, String mealType, String dishType,
            String dietType, Integer servings, Integer preparationTime, String mainPhoto, List<String> allergens,
            Double averageRating, Integer ratingCount) {

        this.id = id;
        this.name = name;
        this.author = author;
        this.mealType = mealType;
        this.dishType = dishType;
        this.dietType = dietType;
        this.servings = servings;
        this.preparationTime = preparationTime;
        this.mainPhoto = mainPhoto;
        this.allergens = allergens;
        this.averageRating = averageRating;
        this.ratingCount = ratingCount;
    }
    public RecipeSummaryDTO(Recipe recipe) {
        this(
                recipe.getId(),
                recipe.getName(),
                recipe.getAuthor().getUsername(),
                recipe.getMealType() != null ? recipe.getMealType().getName() : null,
                recipe.getDishType() != null ? recipe.getDishType().getName() : null,
                recipe.getDietType() != null ? recipe.getDietType().getName() : null,
                recipe.getServings(),
                recipe.getPreparationTime(),
                recipe.getMainPhoto(),
                recipe.getIngredients().stream()
                        .flatMap(ri -> ri.getIngredient().getAllergens().stream())
                        .map(Allergen::getName)
                        .distinct()
                        .collect(Collectors.toList()),
                recipe.getRatings().stream()
                        .mapToInt(RecipeRating::getValue)
                        .average()
                        .orElse(0.0),
                recipe.getRatings().size()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAuthor() {
        return author;
    }

    public String getMealType() {
        return mealType;
    }

    public String getDishType() {
        return dishType;
    }

    public String getDietType() {
        return dietType;
    }

    public Integer getServings() {
        return servings;
    }

    public Integer getPreparationTime() {
        return preparationTime;
    }

    public String getMainPhoto() {
        return mainPhoto;
    }

    public List<String> getAllergens() {
        return allergens;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public Integer getRatingCount() {
        return ratingCount;
    }
}