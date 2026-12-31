package com.recipes.backend.service;

import com.recipes.backend.domain.Ingredient;
import com.recipes.backend.domain.MeasurementUnit;
import com.recipes.backend.domain.User;
import com.recipes.backend.domain.UserIngredient;
import com.recipes.backend.dto.AddUserIngredientDTO;
import com.recipes.backend.dto.UserIngredientDTO;
import com.recipes.backend.repository.IngredientRepository;
import com.recipes.backend.repository.UserIngredientRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class UserIngredientService {

    private final UserIngredientRepository userIngredientRepository;
    private final IngredientRepository ingredientRepository;
    private final UserRepository userRepository;

    public UserIngredientService(
            UserIngredientRepository userIngredientRepository,
            IngredientRepository ingredientRepository,
            UserRepository userRepository
    ) {
        this.userIngredientRepository = userIngredientRepository;
        this.ingredientRepository = ingredientRepository;
        this.userRepository = userRepository;
    }

    public List<UserIngredientDTO> getUserIngredients(Long userId) {
        List<UserIngredient> ingredients = userIngredientRepository.findAllByUser_Id(userId);

        return ingredients.stream()
                .map(UserIngredientDTO::new)
                .toList();
    }

    @Transactional
    public UserIngredientDTO addUserIngredient(AddUserIngredientDTO dto) {
        if (dto.getUserId() == null) {
            throw new IllegalArgumentException("Korisnik je obavezan.");
        }

        User user = userRepository.findById(dto.getUserId()).orElseThrow(() -> new IllegalArgumentException("Korisnik ne postoji."));

        Ingredient ingredient;
        if (dto.getIngredientId() != null) {
            ingredient = ingredientRepository.findById(dto.getIngredientId()).orElseThrow(() -> new IllegalArgumentException("Namirnica ne postoji."));
        } else {
            if (dto.getName() == null || dto.getName().isBlank()) {
                throw new IllegalArgumentException("Naziv namirnice je obavezan.");
            }

            ingredient = ingredientRepository.findFirstByNameIgnoreCase(dto.getName().trim())
                    .orElseThrow(() -> new IllegalArgumentException("Namirnica ne postoji u predefinisanoj listi."));
        }

        //da li vec postoji
        if (userIngredientRepository.existsByUser_IdAndIngredient_Id(user.getId(), ingredient.getId())) {
            throw new IllegalArgumentException("Ova namirnica se vec nalazi u vasoj evidenciji.");
        }

        if (dto.getQuantity() != null && dto.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Kolicina mora biti veca od nule.");
        }

        if (dto.getExpirationDate() != null && dto.getExpirationDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Datum isteka ne moze biti u proslosti.");
        }

        UserIngredient userIngredient = new UserIngredient();
        userIngredient.setUser(user);
        userIngredient.setIngredient(ingredient);
        userIngredient.setBrand(dto.getBrand());
        userIngredient.setQuantity(dto.getQuantity());

        if (dto.getUnit() != null && !dto.getUnit().isBlank()) {
            try {
                userIngredient.setUnit(MeasurementUnit.valueOf(dto.getUnit().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Nepoznata merna jedinica.");
            }
        }

        userIngredient.setExpirationDate(dto.getExpirationDate());
        UserIngredient saved = userIngredientRepository.save(userIngredient);

        return new UserIngredientDTO(saved);
    }

    @Transactional
    public void deleteUserIngredient(Long userId, Long id) {
        UserIngredient userIngredient = userIngredientRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Namirnica nije pronadjena u vasoj evidenciji."));

        userIngredientRepository.delete(userIngredient);
    }
}