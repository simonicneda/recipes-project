package com.recipes.backend.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// recept moze da bude samo jednom u omiljenim
@Entity
@Table(name = "favorite_recipes",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "recipe_id"})})

public class FavoriteRecipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    private LocalDateTime createdAt;

    public FavoriteRecipe() {}

    public FavoriteRecipe(User user, Recipe recipe) {
        this.user = user;
        this.recipe = recipe;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}