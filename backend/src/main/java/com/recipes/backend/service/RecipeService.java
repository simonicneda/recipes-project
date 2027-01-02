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
import com.recipes.backend.domain.RecipeOrigin;
import com.recipes.backend.domain.RecipePhoto;
import com.recipes.backend.dto.RecipeOriginDTO;
import com.recipes.backend.dto.RecipeDetailsDTO;
import org.springframework.transaction.annotation.Transactional;
import com.recipes.backend.exceptions.ForbiddenException;
import com.recipes.backend.repository.CommentRepository;
import com.recipes.backend.repository.RecipeRatingRepository;
import com.recipes.backend.domain.PreparationStep;
import com.recipes.backend.dto.PreparationStepDTO;
import java.util.HashSet;
import java.util.Set;
import com.recipes.backend.repository.FavoriteRecipeRepository;
@Service
public class RecipeService {
    private static final int MAX_ADDITIONAL_PHOTOS = 5;
    private static final int MAX_STEP_PHOTOS = 3;
    private final RecipeRepository recipeRepository;
    private final RecipeTypeRepository recipeTypeRepository;
    private final UserRepository userRepository;
    private final RecipePhotoService recipePhotoService;
    private final IngredientRepository ingredientRepository;
    private final RecipeRatingRepository ratingRepository;
    private final CommentRepository commentRepository;
    private final FavoriteRecipeRepository favoriteRepository;

    public RecipeService(RecipeRepository recipeRepository, RecipeTypeRepository recipeTypeRepository,
                         UserRepository userRepository, RecipePhotoService recipePhotoService,
                         IngredientRepository ingredientRepository, RecipeRatingRepository ratingRepository,
                         CommentRepository commentRepository, FavoriteRecipeRepository favoriteRepository){
        this.recipeRepository=recipeRepository;
        this.recipeTypeRepository=recipeTypeRepository;
        this.userRepository=userRepository;
        this.recipePhotoService=recipePhotoService;
        this.ingredientRepository=ingredientRepository;
        this.ratingRepository=ratingRepository;
        this.commentRepository=commentRepository;
        this.favoriteRepository=favoriteRepository;
    }

    @Transactional
    public RecipeSummaryDTO createRecipe(Long authorId, CreateRecipeDTO dto, MultipartFile photo,
                                         List<MultipartFile> additionalPhotos, List<MultipartFile> stepPhotos) {
        if (additionalPhotos != null && additionalPhotos.size() > MAX_ADDITIONAL_PHOTOS)
            throw new BadRequestException("Dozvoljeno je najviše " + MAX_ADDITIONAL_PHOTOS + " dodatnih fotografija");
        Recipe original = findOriginal(authorId, dto.originalRecipeId());
        // modifikacija sme da zadrži slike koraka originala
        checkStepPhotos(dto.steps(), stepPhotos, original == null ? Set.of() : stepPhotosOf(original));

        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));

        Recipe recipe = new Recipe();
        recipe.setAuthor(author);
        fillRecipe(recipe, dto);
        if (original != null) {
            recipe.setModification(true);
            recipe.setOriginalRecipe(original);
            recipe.setChanges(emptyToNull(dto.changes()));
        }
        boolean keepOriginalPhoto = original != null && (photo == null || photo.isEmpty());
        recipe.setMainPhoto(keepOriginalPhoto ? original.getMainPhoto() : recipePhotoService.save(photo));
        if (original != null && (additionalPhotos == null || additionalPhotos.isEmpty())) {
            copyAdditionalPhotos(recipe, original);
        } else {
            addAdditionalPhotos(recipe, additionalPhotos);
        }
        addSteps(recipe, dto.steps(), stepPhotos);

        return new RecipeSummaryDTO(recipeRepository.save(recipe));
    }

    @Transactional
    public RecipeDetailsDTO updateRecipe(Long userId, Long recipeId, CreateRecipeDTO dto, MultipartFile photo,
                                         List<MultipartFile> additionalPhotos, List<MultipartFile> stepPhotos) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Recept ne postoji"));

        if (!recipe.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("Možeš da menjaš samo svoj recept");
        }

        checkStepPhotos(dto.steps(), stepPhotos, stepPhotosOf(recipe));
        recipe.getIngredients().clear();
        fillRecipe(recipe, dto);

        if (recipe.isModification()) {
            recipe.setChanges(emptyToNull(dto.changes()));
        }
        if (photo != null && !photo.isEmpty()) {
            recipe.setMainPhoto(recipePhotoService.save(photo));
        }

        if (additionalPhotos != null && !additionalPhotos.isEmpty()) {
            if (additionalPhotos.size() > MAX_ADDITIONAL_PHOTOS)
                throw new BadRequestException("Dozvoljeno je najviše " + MAX_ADDITIONAL_PHOTOS + " dodatnih fotografija");
            recipe.getAdditionalPhotos().clear();
            addAdditionalPhotos(recipe, additionalPhotos);
        }

        if (dto.steps() != null) {
            recipe.getPreparationSteps().clear();
            addSteps(recipe, dto.steps(), stepPhotos);
        }
        return new RecipeDetailsDTO(recipeRepository.save(recipe));
    }

    // podaci koji se isto popunjavaju pri dodavanju i pri izmeni
    private void fillRecipe(Recipe recipe, CreateRecipeDTO dto) {
        recipe.setName(dto.name().trim());
        recipe.setMealType(findType(dto.mealTypeId(), RecipeTypeCategory.MEAL));
        recipe.setDishType(findType(dto.dishTypeId(), RecipeTypeCategory.DISH));
        recipe.setDietType(findType(dto.dietTypeId(), RecipeTypeCategory.DIET));
        recipe.setServings(dto.servings());
        recipe.setPreparationTime(dto.preparationTime());
        addIngredients(recipe, dto.ingredients());
        recipe.setVideoUrl(emptyToNull(dto.videoUrl()));
        recipe.setStory(emptyToNull(dto.story()));
        recipe.setOrigin(toOrigin(dto.origin()));
    }
    private void addAdditionalPhotos(Recipe recipe, List<MultipartFile> photos) {
        if (photos == null) return;

        int order = 1;
        for (MultipartFile photo : photos) {
            RecipePhoto recipePhoto = new RecipePhoto();
            recipePhoto.setPhotoUrl(recipePhotoService.save(photo));
            recipePhoto.setDisplayOrder(order++);
            recipe.addPhoto(recipePhoto);
        }
    }

    // original mora da postoji i da bude tuđi recept
    private Recipe findOriginal(Long authorId, Long originalRecipeId) {
        if (originalRecipeId == null) return null;

        Recipe original = recipeRepository.findById(originalRecipeId)
                .orElseThrow(() -> new NotFoundException("Originalni recept ne postoji"));
        if (original.getAuthor().getId().equals(authorId))
            throw new BadRequestException("Ne možeš da napraviš modifikaciju svog recepta");
        return original;
    }

    private Set<String> stepPhotosOf(Recipe recipe) {
        Set<String> photos = new HashSet<>();
        for (PreparationStep step : recipe.getPreparationSteps()) {
            photos.addAll(step.getPhotos());
        }
        return photos;
    }

    private void copyAdditionalPhotos(Recipe recipe, Recipe original) {
        int order = 1;
        for (RecipePhoto originalPhoto : original.getAdditionalPhotos()) {
            RecipePhoto copy = new RecipePhoto();
            copy.setPhotoUrl(originalPhoto.getPhotoUrl());
            copy.setDisplayOrder(order++);
            recipe.addPhoto(copy);
        }
    }

    private void checkStepPhotos(List<PreparationStepDTO> steps, List<MultipartFile> stepPhotos,
                                 Set<String> allowedPhotos) {
        int expected = 0;
        if (steps != null) {
            for (PreparationStepDTO step : steps) {
                int newCount = step.photoCount() == null ? 0 : step.photoCount();
                List<String> kept = step.existingPhotos() == null ? List.of() : step.existingPhotos();

                if (newCount + kept.size() > MAX_STEP_PHOTOS)
                    throw new BadRequestException("Korak može imati najviše " + MAX_STEP_PHOTOS + " fotografije");
                for (String path : kept) {
                    if (!allowedPhotos.contains(path))
                        throw new BadRequestException("Fotografija koraka ne pripada ovom receptu");
                }
                expected += newCount;
            }
        }
        int received = stepPhotos == null ? 0 : stepPhotos.size();
        if (expected != received)
            throw new BadRequestException("Broj fotografija koraka ne odgovara poslatim fotografijama");
    }

    private void addSteps(Recipe recipe, List<PreparationStepDTO> steps, List<MultipartFile> stepPhotos) {
        if (steps == null) return;

        int photoIndex = 0;
        int stepNumber = 1;
        for (PreparationStepDTO dto : steps) {
            PreparationStep step = new PreparationStep();
            step.setStepNumber(stepNumber++);
            step.setTitle(dto.title().trim());
            step.setDescription(dto.description().trim());
            step.setPreparationType(dto.preparationType());
            step.setDuration(dto.duration());
            // prvo stare slike, pa onda nove
            if (dto.existingPhotos() != null) {
                step.getPhotos().addAll(dto.existingPhotos());
            }
            int count = dto.photoCount() == null ? 0 : dto.photoCount();
            for (int i = 0; i < count; i++) {
                step.getPhotos().add(recipePhotoService.save(stepPhotos.get(photoIndex++)));
            }
            recipe.addPreparationStep(step);
        }
    }

    @Transactional
    public void deleteRecipe(Long userId, Long recipeId) {
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new NotFoundException("Recept ne postoji"));
        if (!recipe.getAuthor().getId().equals(userId)) {
            throw new ForbiddenException("Možeš da obrišeš samo svoj recept");
        }
        //prvo sve sto pokazuje na recept, pa onda sam recept
        ratingRepository.deleteByRecipeId(recipeId);
        commentRepository.deleteByRecipeId(recipeId);
        favoriteRepository.deleteByRecipeId(recipeId);
        recipeRepository.removeOriginalLink(recipeId);
        // namirnice, slike i koraci se brisu sami jer je cascade
        recipeRepository.delete(recipe);
    }
    private RecipeOrigin toOrigin(RecipeOriginDTO dto) {
        if (dto == null) return null;

        RecipeOrigin origin = new RecipeOrigin();
        origin.setCountry(emptyToNull(dto.country()));
        origin.setRegion(emptyToNull(dto.region()));
        origin.setCity(emptyToNull(dto.city()));
        return origin;
    }

    // prazno polje iz forme se u bazi cuva kao null
    private String emptyToNull(String text) {
        return text == null || text.isBlank() ? null : text.trim();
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
    @Transactional(readOnly = true)
    public RecipeDetailsDTO getRecipe(Long id) {
        Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recept ne postoji"));
        return new RecipeDetailsDTO(recipe);
    }

    public Page<RecipeSummaryDTO> searchRecipes(String name, Long mealTypeId, Long dishTypeId, Long dietTypeId,
                                                Integer minPreparationTime, Integer maxPreparationTime,
                                                List<Long> allergenIds, List<Long> availableIngredientIds,Integer maxMissingIngredients,
                                                int page, int size){
        Specification<Recipe> specification=Specification.where(RecipeSpecifications.hasName(name))
                .and(RecipeSpecifications.hasMealType(mealTypeId))
                .and(RecipeSpecifications.hasDishType(dishTypeId))
                .and(RecipeSpecifications.hasDietType(dietTypeId))
                .and(RecipeSpecifications.hasMinPreparationTime(minPreparationTime))
                .and(RecipeSpecifications.hasMaxPreparationTime(maxPreparationTime))
                .and(RecipeSpecifications.excludeAllergens(allergenIds))
                .and(RecipeSpecifications.hasAvailableIngredients(availableIngredientIds, maxMissingIngredients));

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

    @Transactional(readOnly = true)
    public Page<RecipeSummaryDTO> getModifications(Long recipeId, int page, int size) {
        if (!recipeRepository.existsById(recipeId)) {
            throw new NotFoundException("Recept ne postoji");
        }
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        return recipeRepository.findByOriginalRecipeId(recipeId, pageable).map(RecipeSummaryDTO::new);
    }
}