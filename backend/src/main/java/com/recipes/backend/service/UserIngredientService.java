package com.recipes.backend.service;

import com.recipes.backend.domain.UserIngredient;
import com.recipes.backend.dto.UserIngredientDTO;
import com.recipes.backend.repository.UserIngredientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserIngredientService {

    private final UserIngredientRepository userIngredientRepository;

    public UserIngredientService(UserIngredientRepository userIngredientRepository) {
        this.userIngredientRepository = userIngredientRepository;
    }

    public List<UserIngredientDTO> getUserIngredients(Long userId) {
        List<UserIngredient> ingredients = userIngredientRepository.findAllByUser_Id(userId);

        return ingredients.stream()
                .map(UserIngredientDTO::new)
                .toList();
    }
}