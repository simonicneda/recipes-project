package com.recipes.backend.repository;

import com.recipes.backend.domain.UserIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserIngredientRepository extends JpaRepository<UserIngredient, Long> {

    List<UserIngredient> findAllByUser_Id(Long userId);
    boolean existsByUser_IdAndIngredient_Id(Long userId, Long ingredientId);
}