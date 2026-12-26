package com.recipes.backend.service;

import com.recipes.backend.domain.FavoriteRecipe;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.FavoriteRecipeRepository;
import com.recipes.backend.repository.RecipeRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteRecipeService {

    private final FavoriteRecipeRepository favoriteRepository;
    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    public FavoriteRecipeService(FavoriteRecipeRepository favoriteRepository, RecipeRepository recipeRepository,
                                 UserRepository userRepository) {
        this.favoriteRepository = favoriteRepository;
        this.recipeRepository = recipeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void addFavorite(Long userId, Long recipeId) {
        Recipe recipe = findRecipe(recipeId);
        if (favoriteRepository.existsByUserIdAndRecipeId(userId, recipeId)) {
            return;
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));
        favoriteRepository.save(new FavoriteRecipe(user, recipe));
    }

    @Transactional
    public void removeFavorite(Long userId, Long recipeId) {
        findRecipe(recipeId);
        favoriteRepository.deleteByUserIdAndRecipeId(userId, recipeId);
    }

    public boolean isFavorite(Long userId, Long recipeId) {
        findRecipe(recipeId);
        return favoriteRepository.existsByUserIdAndRecipeId(userId, recipeId);
    }

    @Transactional(readOnly = true)
    public Page<RecipeSummaryDTO> getFavorites(Long userId, int page, int size) {
        return favoriteRepository.findRecipesByUserId(userId, PageRequest.of(page, size))
                .map(RecipeSummaryDTO::new);
    }

    private Recipe findRecipe(Long recipeId) {
        return recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Recept ne postoji"));
    }
}