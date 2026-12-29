package com.recipes.backend.dto;

import com.recipes.backend.domain.UserIngredient;

import java.math.BigDecimal;
import java.time.LocalDate;

public class UserIngredientDTO {

    private Long id;
    private Long ingredientId;
    private String name;
    private String brand;
    private BigDecimal quantity;
    private String unit;
    private LocalDate expirationDate;

    public UserIngredientDTO(UserIngredient userIngredient) {
        this.id = userIngredient.getId();
        this.ingredientId = userIngredient.getIngredient().getId();
        this.name = userIngredient.getIngredient().getName();
        this.brand = userIngredient.getBrand();
        this.quantity = userIngredient.getQuantity();
        this.unit = userIngredient.getUnit() != null
                ? userIngredient.getUnit().name()
                : null;
        this.expirationDate = userIngredient.getExpirationDate();
    }

    public Long getId() {
        return id;
    }

    public Long getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }
}