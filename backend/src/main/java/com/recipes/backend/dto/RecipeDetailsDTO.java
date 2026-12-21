package com.recipes.backend.dto;

import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeIngredient;
import com.recipes.backend.domain.RecipeOrigin;
import com.recipes.backend.domain.RecipePhoto;

import java.util.ArrayList;
import java.util.List;

// sve sto ima kartica recepta, plus podaci koji se vide tek na stranici recepta
public class RecipeDetailsDTO extends RecipeSummaryDTO {

    private final Long authorId;
    private final List<RecipeIngredientDetailsDTO> ingredients = new ArrayList<>();
    private final List<String> additionalPhotos = new ArrayList<>();
    private final String videoUrl;
    private final String story;
    private final RecipeOriginDTO origin;

    public RecipeDetailsDTO(Recipe recipe) {
        super(recipe);
        this.authorId = recipe.getAuthor().getId();
        this.videoUrl = recipe.getVideoUrl();
        this.story = recipe.getStory();

        RecipeOrigin recipeOrigin = recipe.getOrigin();
        this.origin = recipeOrigin == null ? null : new RecipeOriginDTO(
                recipeOrigin.getCountry(), recipeOrigin.getRegion(), recipeOrigin.getCity());

        for (RecipeIngredient item : recipe.getIngredients()) {
            ingredients.add(new RecipeIngredientDetailsDTO(item));
        }
        for (RecipePhoto photo : recipe.getAdditionalPhotos()) {
            additionalPhotos.add(photo.getPhotoUrl());
        }
    }

    public Long getAuthorId() { return authorId; }
    public List<RecipeIngredientDetailsDTO> getIngredients() { return ingredients; }
    public List<String> getAdditionalPhotos() { return additionalPhotos; }
    public String getVideoUrl() { return videoUrl; }
    public String getStory() { return story; }
    public RecipeOriginDTO getOrigin() { return origin; }
}