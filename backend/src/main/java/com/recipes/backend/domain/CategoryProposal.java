package com.recipes.backend.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "category_proposals")
public class CategoryProposal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String ingredientName;

    @Column(nullable = false)
    private String proposedName;

    @Column(length = 1000)
    private String explanation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoryProposalStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private String alternativeCategory;

    @Version
    private Long version;

    public CategoryProposal() {
    }

    public CategoryProposal(String ingredientName,
                            String proposedName,
                            String explanation,
                            User author) {

        this.ingredientName = ingredientName;
        this.proposedName = proposedName;
        this.explanation = explanation;
        this.author = author;
        this.status = CategoryProposalStatus.PENDING;
        this.createdAt = LocalDateTime.now();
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

    public User getAuthor() {
        return author;
    }

    public CategoryProposalStatus getStatus() {
        return status;
    }

    public void setStatus(CategoryProposalStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getAlternativeCategory() {
        return alternativeCategory;
    }

    public void setAlternativeCategory(
            String alternativeCategory) {
        this.alternativeCategory = alternativeCategory;
    }
}