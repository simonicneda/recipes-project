package com.recipes.backend.repository;

import com.recipes.backend.domain.RecipePhoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipePhotoRepository extends JpaRepository<RecipePhoto, Long> {
}