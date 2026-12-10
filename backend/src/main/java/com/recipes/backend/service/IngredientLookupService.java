package com.recipes.backend.service;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Ingredient;
import com.recipes.backend.dto.IngredientLookupDTO;
import com.recipes.backend.repository.IngredientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class IngredientLookupService {

    private final IngredientRepository ingredientRepository;

    public IngredientLookupService(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Transactional(readOnly = true)
    public List<IngredientLookupDTO> searchIngredients(String name) {
        List<Ingredient> ingredients = ingredientRepository
                .findDistinctByNameContainingIgnoreCaseOrderByNameAscIdAsc(name.strip());

        List<IngredientLookupDTO> results = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            List<Long> allergenIds = new ArrayList<>();

            for (Allergen allergen : ingredient.getAllergens()) {
                allergenIds.add(allergen.getId());
            }
            allergenIds.sort(Long::compareTo);

            results.add(new IngredientLookupDTO(
                    ingredient.getId(),
                    ingredient.getName(),
                    ingredient.getCategory().getId(),
                    ingredient.getCategory().getName(),
                    ingredient.getUnit(),
                    ingredient.getType().name().toLowerCase(Locale.ROOT),
                    allergenIds
            ));
        }

        return results;
    }
}