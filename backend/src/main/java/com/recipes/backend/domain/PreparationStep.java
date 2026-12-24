package com.recipes.backend.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "preparation_steps")
public class PreparationStep {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipe_id", nullable = false)
    private Recipe recipe;

    @Column(nullable = false)
    private Integer stepNumber;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PreparationType preparationType;

    // u minutima, može da izostane za pripremu bez termičke obrade i ostalo
    private Integer duration;

    // nazivi fajlova slika, čuvaju se redom kojim su dodate
    @ElementCollection
    @CollectionTable(name = "preparation_step_photos", joinColumns = @JoinColumn(name = "step_id"))
    @OrderColumn(name = "display_order")
    @Column(name = "photo_url", nullable = false)
    private List<String> photos = new ArrayList<>();

    public PreparationStep() {}

    public Long getId() {
        return id;
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public Integer getStepNumber() {
        return stepNumber;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public PreparationType getPreparationType() {
        return preparationType;
    }

    public Integer getDuration() {
        return duration;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setRecipe(Recipe recipe) {
        this.recipe = recipe;
    }

    public void setStepNumber(Integer stepNumber) {
        this.stepNumber = stepNumber;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setPreparationType(PreparationType preparationType) {
        this.preparationType = preparationType;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }
}