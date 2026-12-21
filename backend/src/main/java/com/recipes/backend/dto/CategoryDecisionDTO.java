package com.recipes.backend.dto;

import com.recipes.backend.domain.CategoryProposalStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CategoryDecisionDTO {

    @NotNull
    private CategoryProposalStatus status;

    @Size(max = 255)
    private String alternativeCategory;

    public CategoryProposalStatus getStatus() {
        return status;
    }

    public void setStatus(CategoryProposalStatus status) {
        this.status = status;
    }

    public String getAlternativeCategory() {
        return alternativeCategory;
    }

    public void setAlternativeCategory(
            String alternativeCategory) {

        this.alternativeCategory = alternativeCategory;
    }
}