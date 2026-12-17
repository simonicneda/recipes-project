package com.recipes.backend.service;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeRating;
import com.recipes.backend.dto.PopularRecipeDTO;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.repository.RecipeRepository;
import com.recipes.backend.specification.RecipeSpecifications;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import com.recipes.backend.domain.RecipeType;
import com.recipes.backend.domain.RecipeTypeCategory;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.CreateRecipeDTO;
import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.RecipeTypeRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.web.multipart.MultipartFile;
import com.recipes.backend.domain.Ingredient;
import com.recipes.backend.domain.RecipeIngredient;
import com.recipes.backend.dto.RecipeIngredientDTO;
import com.recipes.backend.repository.IngredientRepository;
@Service
public class RecipeService {
    private final RecipeRepository recipeRepository;
    private final RecipeTypeRepository recipeTypeRepository;
    private final UserRepository userRepository;
    private final RecipePhotoService recipePhotoService;
    private final IngredientRepository ingredientRepository;

    public RecipeService(RecipeRepository recipeRepository, RecipeTypeRepository recipeTypeRepository,
                         UserRepository userRepository, RecipePhotoService recipePhotoService,
                         IngredientRepository ingredientRepository){
        this.recipeRepository=recipeRepository;
        this.recipeTypeRepository=recipeTypeRepository;
        this.userRepository=userRepository;
        this.recipePhotoService=recipePhotoService;
        this.ingredientRepository=ingredientRepository;
    }

    public RecipeSummaryDTO createRecipe(Long authorId, CreateRecipeDTO dto, MultipartFile photo) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));

        Recipe recipe = new Recipe();
        recipe.setAuthor(author);
        recipe.setName(dto.name().trim());
        recipe.setMealType(findType(dto.mealTypeId(), RecipeTypeCategory.MEAL));
        recipe.setDishType(findType(dto.dishTypeId(), RecipeTypeCategory.DISH));
        recipe.setDietType(findType(dto.dietTypeId(), RecipeTypeCategory.DIET));
        recipe.setServings(dto.servings());
        recipe.setPreparationTime(dto.preparationTime());
        addIngredients(recipe, dto.ingredients());
        // fotografija ide poslednja, da se ne sačuva na disk ako neki tip nije ispravan
        recipe.setMainPhoto(recipePhotoService.save(photo));

        return new RecipeSummaryDTO(recipeRepository.save(recipe));
    }
    private void addIngredients(Recipe recipe, List<RecipeIngredientDTO> items) {
        if (items == null) return;

        for (RecipeIngredientDTO item : items) {
            Ingredient ingredient = ingredientRepository.findById(item.ingredientId())
                    .orElseThrow(() -> new BadRequestException("Izabrana namirnica ne postoji"));

            RecipeIngredient recipeIngredient = new RecipeIngredient(ingredient, item.quantity());
            if (item.quantity() != null && item.unit() != null) {
                recipeIngredient.setUnit(item.unit());
            }
            recipe.addIngredient(recipeIngredient);
        }
    }

    private RecipeType findType(Long id, RecipeTypeCategory category) {
        return recipeTypeRepository.findById(id)
                .filter(type -> type.getCategory() == category)
                .orElseThrow(() -> new BadRequestException("Izabrani tip recepta nije ispravan"));
    }

    public Page<RecipeSummaryDTO> searchRecipes(String name, Long mealTypeId, Long dishTypeId, Long dietTypeId,
                                                Integer minPreparationTime, Integer maxPreparationTime,
                                                List<Long> allergenIds, List<Long> availableIngredientIds,
                                                int page, int size){
        Specification<Recipe> specification=Specification.where(RecipeSpecifications.hasName(name))
                .and(RecipeSpecifications.hasMealType(mealTypeId))
                .and(RecipeSpecifications.hasDishType(dishTypeId))
                .and(RecipeSpecifications.hasDietType(dietTypeId))
                .and(RecipeSpecifications.hasMinPreparationTime(minPreparationTime))
                .and(RecipeSpecifications.hasMaxPreparationTime(maxPreparationTime))
                .and(RecipeSpecifications.excludeAllergens(allergenIds))
                .and(RecipeSpecifications.hasAvailableIngredients(availableIngredientIds));;

        Pageable pageable=PageRequest.of(page,size);
        Page<Recipe> recipes=recipeRepository.findAll(specification,pageable);
        return recipes.map(RecipeSummaryDTO::new);
    }

    public Page<RecipeSummaryDTO> getRecipesByAuthor(Long authorId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return recipeRepository.findByAuthorId(authorId, pageable).map(RecipeSummaryDTO::new);
    }
    public Page<RecipeSummaryDTO> getLatestRecipes(Pageable pageable) {
        return recipeRepository.findTop10ByOrderByCreatedAtDesc(pageable).map(RecipeSummaryDTO::new);
    }

    public Page<RecipeSummaryDTO> getPopularRecipes(Pageable pageable){
        LocalDateTime since =LocalDateTime.now().minusDays(30);
        Page<PopularRecipeDTO> popular=recipeRepository.findPopularRecipes(since,pageable);

        List<Long> ids=popular.stream().map(PopularRecipeDTO::getRecipeId).toList();
        List<Recipe> recipes=recipeRepository.findAllByIdIn(ids);
        Map<Long,Recipe> recipeMap=recipes.stream().collect(Collectors.toMap(Recipe::getId,recipe -> recipe));

        List<RecipeSummaryDTO> content=ids.stream().map(recipeMap::get).filter(Objects::nonNull)
                .map(RecipeSummaryDTO::new).toList();
        return new PageImpl<>(content,pageable,popular.getTotalElements());
    }

}
