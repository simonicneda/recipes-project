package com.recipes.backend.service;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Ingredient;
import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.AllergenRepository;
import com.recipes.backend.repository.IngredientRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
@Transactional
public class AllergenAdminService {

    private final AllergenRepository allergenRepository;
    private final IngredientRepository ingredientRepository;

    public AllergenAdminService(AllergenRepository allergenRepository,
                                IngredientRepository ingredientRepository) {
        this.allergenRepository = allergenRepository;
        this.ingredientRepository = ingredientRepository;
    }

    public Allergen createAllergen(String name) {
        String trimmedName = name.strip();
        checkName(trimmedName);
        return saveAllergen(new Allergen(trimmedName));
    }

    public Allergen renameAllergen(Long id, String name) {
        Allergen allergen = findAllergen(id);
        String trimmedName = name.strip();

        if (!allergen.getName().equalsIgnoreCase(trimmedName)) {
            checkName(trimmedName);
        }

        allergen.setName(trimmedName);
        return saveAllergen(allergen);
    }

    public void deleteAllergen(Long id) {
        Allergen allergen = findAllergen(id);

        try {
            allergenRepository.delete(allergen);
            allergenRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ovaj alergen je povezan sa namirnicama.", exception);
        }
    }

    public void replaceIngredientAllergens(Long ingredientId, Set<Long> allergenIds) {
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new NotFoundException("Namirnica nije pronađena."));

        List<Allergen> allergens = allergenRepository.findAllById(allergenIds);
        if (allergens.size() != allergenIds.size()) {
            throw new BadRequestException("Najmanje jedan izabrani alergen ne postoji.");
        }

        ingredient.getAllergens().clear();
        ingredient.getAllergens().addAll(allergens);
    }

    private Allergen findAllergen(Long id) {
        return allergenRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Alergen nije pronađen."));
    }

    private void checkName(String name) {
        if (allergenRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Alergen sa tim nazivom već postoji.");
        }
    }

    private Allergen saveAllergen(Allergen allergen) {
        try {
            return allergenRepository.saveAndFlush(allergen);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Alergen sa tim nazivom već postoji.", exception);
        }
    }
}