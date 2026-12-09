package com.recipes.backend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "recipe_photos")
public class RecipePhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Column(nullable = false)
    private String photoUrl;

    private Integer displayOrder;

    public RecipePhoto() {}

    public Long getId() {
        return id;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}