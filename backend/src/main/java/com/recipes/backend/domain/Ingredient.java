package com.recipes.backend.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ingredients")
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private IngredientCategory category;

    @Enumerated(EnumType.STRING)
    private MeasurementUnit unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IngredientType type;

    private String brandColor;

    @ManyToMany
    @JoinTable(
            name = "ingredient_allergens",
            joinColumns = @JoinColumn(name = "ingredient_id"),
            inverseJoinColumns = @JoinColumn(name = "allergen_id")
    )
    private Set<Allergen> allergens = new HashSet<>();

    public Ingredient() {}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public IngredientCategory getCategory() {
        return category;
    }

    public MeasurementUnit getUnit() {
        return unit;
    }

    public IngredientType getType() {
        return type;
    }

    public String getBrandColor() {
        return brandColor;
    }

    public Set<Allergen> getAllergens() {
        return allergens;
    }
}