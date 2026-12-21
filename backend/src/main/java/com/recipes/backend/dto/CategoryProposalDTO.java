package com.recipes.backend.dto;

import com.recipes.backend.domain.CategoryProposal;
import com.recipes.backend.domain.CategoryProposalStatus;

import java.time.LocalDateTime;

public class CategoryProposalDTO {

    private final Long id;
    private final String ingredientName;
    private final String proposedName;
    private final String explanation;
    private final String author;
    private final CategoryProposalStatus status;
    private final LocalDateTime createdAt;
    private final String alternativeCategory;

    public CategoryProposalDTO(CategoryProposal proposal) {

        this.id = proposal.getId();
        this.ingredientName = proposal.getIngredientName();
        this.proposedName = proposal.getProposedName();
        this.explanation = proposal.getExplanation();
        this.author = proposal.getAuthor().getUsername();
        this.status = proposal.getStatus();
        this.createdAt = proposal.getCreatedAt();
        this.alternativeCategory =
                proposal.getAlternativeCategory();
    }

    public Long getId() {
        return id;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public String getProposedName() {
        return proposedName;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getAuthor() {
        return author;
    }

    public CategoryProposalStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getAlternativeCategory() {
        return alternativeCategory;
    }
}