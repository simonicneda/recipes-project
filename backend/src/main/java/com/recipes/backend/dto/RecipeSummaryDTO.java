package com.recipes.backend.dto;

import java.util.List;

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