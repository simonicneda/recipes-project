package com.recipes.backend.service;

import com.recipes.backend.domain.IngredientCategory;
import com.recipes.backend.domain.RecipeType;
import com.recipes.backend.domain.RecipeTypeCategory;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.IngredientCategoryRepository;
import com.recipes.backend.repository.RecipeTypeRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class CatalogAdminService {
    private final RecipeTypeRepository recipeTypeRepository;
    private final IngredientCategoryRepository ingredientCategoryRepository;

    public CatalogAdminService(RecipeTypeRepository recipeTypeRepository,
                               IngredientCategoryRepository ingredientCategoryRepository) {
        this.recipeTypeRepository = recipeTypeRepository;
        this.ingredientCategoryRepository = ingredientCategoryRepository;
    }

    public RecipeType createRecipeType(String name, RecipeTypeCategory category) {
        String trimmedName = name.strip();
        checkRecipeTypeName(category, trimmedName);
        return recipeTypeRepository.save(new RecipeType(trimmedName, category));
    }

    public RecipeType renameRecipeType(Long id, String name) {
        RecipeType recipeType = findRecipeType(id);
        String trimmedName = name.strip();

        if (!recipeType.getName().equalsIgnoreCase(trimmedName)) {
            checkRecipeTypeName(recipeType.getCategory(), trimmedName);
        }

        recipeType.setName(trimmedName);
        return recipeType;
    }

    public void deleteRecipeType(Long id) {
        RecipeType recipeType = findRecipeType(id);

        try {
            recipeTypeRepository.delete(recipeType);
            recipeTypeRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ovaj tip se koristi u receptima.", exception);
        }
    }

    public IngredientCategory createIngredientCategory(String name) {
        String trimmedName = name.strip();
        checkIngredientCategoryName(trimmedName);
        return saveIngredientCategory(new IngredientCategory(trimmedName));
    }

    public IngredientCategory renameIngredientCategory(Long id, String name) {
        IngredientCategory category = findIngredientCategory(id);
        String trimmedName = name.strip();

        if (!category.getName().equalsIgnoreCase(trimmedName)) {
            checkIngredientCategoryName(trimmedName);
        }

        category.setName(trimmedName);
        return saveIngredientCategory(category);
    }

    public void deleteIngredientCategory(Long id) {
        IngredientCategory category = findIngredientCategory(id);

        try {
            ingredientCategoryRepository.delete(category);
            ingredientCategoryRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ova kategorija se koristi kod namirnica.", exception);
        }
    }

    private RecipeType findRecipeType(Long id) {
        return recipeTypeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Tip recepta nije pronađen."));
    }

    private IngredientCategory findIngredientCategory(Long id) {
        return ingredientCategoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Kategorija namirnica nije pronađena."));
    }

    private void checkRecipeTypeName(RecipeTypeCategory category, String name) {
        if (recipeTypeRepository.existsByCategoryAndNameIgnoreCase(category, name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Tip sa tim nazivom već postoji u ovoj grupi.");
        }
    }

    private void checkIngredientCategoryName(String name) {
        if (ingredientCategoryRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Kategorija sa tim nazivom već postoji.");
        }
    }

    private IngredientCategory saveIngredientCategory(IngredientCategory category) {
        try {
            return ingredientCategoryRepository.saveAndFlush(category);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Kategorija sa tim nazivom već postoji.", exception);
        }
    }
}
