package com.recipes.backend.repository;

import com.recipes.backend.domain.UserIngredient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface UserIngredientRepository extends JpaRepository<UserIngredient, Long> {

    List<UserIngredient> findAllByUser_Id(Long userId);
    boolean existsByUser_IdAndIngredient_Id(Long userId, Long ingredientId);
    Optional<UserIngredient> findByIdAndUser_Id(Long id, Long userId);
    List<UserIngredient> findAllByExpirationDateAndExpirationNotificationSentFalse(LocalDate expirationDate);
}