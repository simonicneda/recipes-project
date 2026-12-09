package com.recipes.backend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "recipe_types")
public class RecipeType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecipeTypeCategory category;

    public RecipeType() {}

    public RecipeType(String name, RecipeTypeCategory category) {
        this.name = name;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public RecipeTypeCategory getCategory() {
        return category;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCategory(RecipeTypeCategory category) {
        this.category = category;
    }
}