package com.recipes.backend.repository;

import com.recipes.backend.domain.Allergen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AllergenRepository extends JpaRepository<Allergen, Long> {

    boolean existsByNameIgnoreCase(String name);
}