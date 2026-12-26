package com.recipes.backend.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "recipes")
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(updatable = false)
    private String authorRegion;

    @ManyToOne
    @JoinColumn(name = "meal_type_id")
    private RecipeType mealType;

    @ManyToOne
    @JoinColumn(name = "dish_type_id")
    private RecipeType dishType;

    @ManyToOne
    @JoinColumn(name = "diet_type_id")
    private RecipeType dietType;

    @Column(nullable = false)
    private Integer servings;

    @Column(nullable = false)
    private Integer preparationTime;

    private String mainPhoto;

    private String videoUrl;

    @Column(columnDefinition = "TEXT")
    private String story;

    @Embedded
    private RecipeOrigin origin;

    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("stepNumber ASC")
    private List<PreparationStep> preparationSteps = new ArrayList<>();

    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    @OneToMany(
            mappedBy = "recipe",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("displayOrder ASC")
    private List<RecipePhoto> additionalPhotos = new ArrayList<>();

    @OneToMany(mappedBy = "recipe")
    private Set<RecipeRating> ratings = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_recipe_id")
    private Recipe originalRecipe;

    @Column(columnDefinition = "TEXT")
    private String changes;

    private boolean modification;

    private LocalDateTime createdAt;

    public Recipe() {}

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        authorRegion = author.getRegion();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public User getAuthor() {
        return author;
    }

    public String getAuthorRegion() {
        return authorRegion;
    }

    public RecipeType getMealType() {
        return mealType;
    }

    public RecipeType getDishType() {
        return dishType;
    }

    public RecipeType getDietType() {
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

    public String getVideoUrl() {
        return videoUrl;
    }

    public String getStory() {
        return story;
    }

    public RecipeOrigin getOrigin() {
        return origin;
    }

    public List<PreparationStep> getPreparationSteps() {
        return preparationSteps;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public List<RecipePhoto> getAdditionalPhotos() {
        return additionalPhotos;
    }

    public Set<RecipeRating> getRatings() {
        return ratings;
    }

    public Recipe getOriginalRecipe() {
        return originalRecipe;
    }

    public String getChanges() {
        return changes;
    }
    public boolean isModification() {
        return modification;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAuthor(User author) {
        this.author = author;
    }

    public void setMealType(RecipeType mealType) {
        this.mealType = mealType;
    }

    public void setDishType(RecipeType dishType) {
        this.dishType = dishType;
    }

    public void setDietType(RecipeType dietType) {
        this.dietType = dietType;
    }

    public void setServings(Integer servings) {
        this.servings = servings;
    }

    public void setPreparationTime(Integer preparationTime) {
        this.preparationTime = preparationTime;
    }

    public void setMainPhoto(String mainPhoto) {
        this.mainPhoto = mainPhoto;
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
    }

    public void setStory(String story) {
        this.story = story;
    }

    public void setOrigin(RecipeOrigin origin) {
        this.origin = origin;
    }

    public void setOriginalRecipe(Recipe originalRecipe) {
        this.originalRecipe = originalRecipe;
    }

    public void setChanges(String changes) {
        this.changes = changes;
    }
    public void setModification(boolean modification) {
        this.modification = modification;
    }

    public void addIngredient(RecipeIngredient ingredient) {
        ingredients.add(ingredient);
        ingredient.setRecipe(this);
    }

    public void addPreparationStep(PreparationStep step) {
        preparationSteps.add(step);
        step.setRecipe(this);
    }

    public void addPhoto(RecipePhoto photo) {
        additionalPhotos.add(photo);
        photo.setRecipe(this);
    }
}