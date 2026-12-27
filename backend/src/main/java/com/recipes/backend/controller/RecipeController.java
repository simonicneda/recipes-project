package com.recipes.backend.controller;
import com.recipes.backend.service.CookingSessionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.service.RecipeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.recipes.backend.dto.RecipeDetailsDTO;
import java.util.List;
import com.recipes.backend.dto.CreateRecipeDTO;
import com.recipes.backend.service.RecipePhotoService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import com.recipes.backend.dto.FavoriteStatusDTO;
import com.recipes.backend.service.FavoriteRecipeService;
import com.recipes.backend.exceptions.BadRequestException;
@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "http://localhost:4200")
public class RecipeController {
    private final RecipeService recipeService;
    private final RecipePhotoService recipePhotoService;
    private final FavoriteRecipeService favoriteRecipeService;
    private final CookingSessionService cookingSessionService;

    public RecipeController(RecipeService recipeService, RecipePhotoService recipePhotoService,
                            FavoriteRecipeService favoriteRecipeService, CookingSessionService cookingSessionService){
        this.recipeService=recipeService;
        this.recipePhotoService=recipePhotoService;
        this.favoriteRecipeService=favoriteRecipeService;
        this.cookingSessionService=cookingSessionService;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRecipe(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Number userId = jwt.getClaim("id");
        recipeService.deleteRecipe(userId.longValue(), id);
    }

    @GetMapping("/{id}/favorite")
    public FavoriteStatusDTO isFavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Number userId = jwt.getClaim("id");
        return new FavoriteStatusDTO(favoriteRecipeService.isFavorite(userId.longValue(), id));
    }

    @PutMapping("/{id}/favorite")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addFavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Number userId = jwt.getClaim("id");
        favoriteRecipeService.addFavorite(userId.longValue(), id);
    }

    @DeleteMapping("/{id}/favorite")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Number userId = jwt.getClaim("id");
        favoriteRecipeService.removeFavorite(userId.longValue(), id);

    }

    @PostMapping("/{id}/cooking")
    @ResponseStatus(HttpStatus.CREATED)
    public void startCooking(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        Number userId = jwt.getClaim("id");
        cookingSessionService.startCooking(userId.longValue(), id);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public RecipeSummaryDTO createRecipe(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestPart("recipe") CreateRecipeDTO dto,
                                         @RequestPart(value = "photo", required = false) MultipartFile photo,
                                         @RequestPart(value = "additionalPhotos", required = false) List<MultipartFile> additionalPhotos,
                                         @RequestPart(value = "stepPhotos", required = false) List<MultipartFile> stepPhotos) {
        //id prijavljenog korisnika upisan je u token pri prijavi
        Number authorId = jwt.getClaim("id");
        return recipeService.createRecipe(authorId.longValue(), dto, photo, additionalPhotos, stepPhotos);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RecipeDetailsDTO updateRecipe(@AuthenticationPrincipal Jwt jwt,
                                         @PathVariable Long id,
                                         @Valid @RequestPart("recipe") CreateRecipeDTO dto,
                                         @RequestPart(value = "photo", required = false) MultipartFile photo,
                                         @RequestPart(value = "additionalPhotos", required = false) List<MultipartFile> additionalPhotos,
                                         @RequestPart(value = "stepPhotos", required = false) List<MultipartFile> stepPhotos) {
        Number userId = jwt.getClaim("id");
        return recipeService.updateRecipe(userId.longValue(), id, dto, photo, additionalPhotos, stepPhotos);
    }

    @GetMapping("/{id}")
    public RecipeDetailsDTO getRecipe(@PathVariable Long id) {
        return recipeService.getRecipe(id);
    }

    @GetMapping("/photos/{fileName}")
    public ResponseEntity<byte[]> getPhoto(@PathVariable String fileName) {
        MediaType type = MediaTypeFactory.getMediaType(fileName).orElse(MediaType.IMAGE_JPEG);
        return ResponseEntity.ok().contentType(type).body(recipePhotoService.load(fileName));
    }
    @GetMapping("/search")
    public Page<RecipeSummaryDTO> searchRecipes(@RequestParam(defaultValue = "")String name, @RequestParam(required = false) Long mealTypeId,
                                                @RequestParam(required = false) Long dishTypeId, @RequestParam(required = false) Long dietTypeId,
                                                @RequestParam(required = false) Integer minPreparationTime, @RequestParam(required = false) Integer maxPreparationTime,
                                                @RequestParam(required = false) List<Long> allergenIds,@RequestParam(required = false) List<Long> availableIngredientIds,
                                                @RequestParam(defaultValue = "0")int page, @RequestParam(defaultValue = "10")int size){
        if(page<0){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Page must be 0 or greater.");
        }
        if(size<1 || size>100){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Page must be between 1 and 100.");
        }

        if (minPreparationTime != null && minPreparationTime < 0 || maxPreparationTime != null && maxPreparationTime < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Preparation time cannot be negative.");
        }

        if (minPreparationTime != null && maxPreparationTime != null && minPreparationTime > maxPreparationTime) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum preparation time cannot exceed maximum.");
        }
        if ((mealTypeId != null && mealTypeId <= 0) || (dishTypeId != null && dishTypeId <= 0) ||
                (dietTypeId != null && dietTypeId <= 0)) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filter IDs must be positive numbers.");
        }
        if (allergenIds != null && allergenIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Allergen IDs must be positive numbers.");
        }

        if (availableIngredientIds != null && availableIngredientIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingredient IDs must be positive numbers.");
        }

        return recipeService.searchRecipes(name,mealTypeId,dishTypeId,dietTypeId,minPreparationTime,maxPreparationTime,allergenIds,
                availableIngredientIds,page,size);
    }

    @GetMapping("/latest")
    public Page<RecipeSummaryDTO> getLatestRecipes(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return recipeService.getLatestRecipes(PageRequest.of(page, size));
    }

    @GetMapping("/popular")
    public Page<RecipeSummaryDTO> getPopularRecipes(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return recipeService.getPopularRecipes(PageRequest.of(page, size));
    }
    @GetMapping("/{id}/modifications")
    public Page<RecipeSummaryDTO> getModifications(@PathVariable Long id,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "10") int size) {
        if (page < 0) throw new BadRequestException("Page mora biti 0 ili veći");
        if (size < 1 || size > 100) throw new BadRequestException("Size mora biti između 1 i 100");
        return recipeService.getModifications(id, page, size);
    }
}
