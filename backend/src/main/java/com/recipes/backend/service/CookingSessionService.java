package com.recipes.backend.service;

import com.recipes.backend.domain.CookingSession;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.CookingSessionRepository;
import com.recipes.backend.repository.RecipeRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CookingSessionService {

    private final CookingSessionRepository cookingSessionRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    public CookingSessionService(CookingSessionRepository cookingSessionRepository, RecipeRepository recipeRepository,
                                 UserRepository userRepository) {
        this.cookingSessionRepository = cookingSessionRepository;
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void startCooking(Long userId, Long recipeId) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Recept ne postoji"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));
        cookingSessionRepository.save(new CookingSession(user, recipe));
    }

    @Transactional(readOnly = true)
    public Page<RecipeSummaryDTO> getRecentlyCooked(Long userId, int page, int size) {
        return cookingSessionRepository.findRecentlyCookedByUserId(userId, PageRequest.of(page, size))
                .map(RecipeSummaryDTO::new);
    }
}