package com.recipes.backend.dto;

import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeIngredient;
import com.recipes.backend.domain.RecipeOrigin;
import com.recipes.backend.domain.RecipePhoto;

import java.util.ArrayList;
import java.util.List;
import com.recipes.backend.domain.PreparationStep;
// sve sto ima kartica recepta, plus podaci koji se vide tek na stranici recepta
public class RecipeDetailsDTO extends RecipeSummaryDTO {

    private final Long authorId;
    private final Long mealTypeId;
    private final Long dishTypeId;
    private final Long dietTypeId;
    private final List<RecipeIngredientDetailsDTO> ingredients = new ArrayList<>();
    private final List<String> additionalPhotos = new ArrayList<>();
    private final List<PreparationStepDetailsDTO> steps = new ArrayList<>();
    private final String videoUrl;
    private final String story;
    private final RecipeOriginDTO origin;
    private final Long originalRecipeId;
    private final String originalRecipeName;
    private final String changes;
    private final boolean modification;

    public RecipeDetailsDTO(Recipe recipe) {
        super(recipe);
        this.authorId = recipe.getAuthor().getId();
        // forma za izmenu bira tipove po id-ju
        this.mealTypeId = recipe.getMealType().getId();
        this.dishTypeId = recipe.getDishType().getId();
        this.dietTypeId = recipe.getDietType().getId();
        this.videoUrl = recipe.getVideoUrl();
        this.story = recipe.getStory();
        Recipe original = recipe.getOriginalRecipe();
        this.originalRecipeId = original == null ? null : original.getId();
        this.originalRecipeName = original == null ? null : original.getName();
        this.changes = recipe.getChanges();
        this.modification = recipe.isModification();

        RecipeOrigin recipeOrigin = recipe.getOrigin();
        this.origin = recipeOrigin == null ? null : new RecipeOriginDTO(
                recipeOrigin.getCountry(), recipeOrigin.getRegion(), recipeOrigin.getCity());

        for (RecipeIngredient item : recipe.getIngredients()) {
            ingredients.add(new RecipeIngredientDetailsDTO(item));
        }
        for (RecipePhoto photo : recipe.getAdditionalPhotos()) {
            additionalPhotos.add(photo.getPhotoUrl());
        }
        for (PreparationStep step : recipe.getPreparationSteps()) {
            steps.add(new PreparationStepDetailsDTO(step));
        }
    }

    public Long getAuthorId() { return authorId; }
    public List<RecipeIngredientDetailsDTO> getIngredients() { return ingredients; }
    public List<String> getAdditionalPhotos() { return additionalPhotos; }
    public List<PreparationStepDetailsDTO> getSteps() { return steps; }
    public String getVideoUrl() { return videoUrl; }
    public String getStory() { return story; }
    public RecipeOriginDTO getOrigin() { return origin; }
    public Long getMealTypeId() { return mealTypeId; }
    public Long getDishTypeId() { return dishTypeId; }
    public Long getDietTypeId() { return dietTypeId; }
    public Long getOriginalRecipeId() { return originalRecipeId; }
    public String getOriginalRecipeName() { return originalRecipeName; }
    public String getChanges() { return changes; }
    public boolean isModification() { return modification; }
}