package com.recipes.backend.controller;

import com.recipes.backend.dto.UpdateProfileDTO;
import com.recipes.backend.dto.UserProfileDTO;
import com.recipes.backend.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import com.recipes.backend.dto.RecipeSummaryDTO;
import com.recipes.backend.exceptions.BadRequestException;
import org.springframework.data.domain.Page;
import com.recipes.backend.exceptions.ForbiddenException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@CrossOrigin
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final RecipeService recipeService;
    private final FavoriteRecipeService favoriteRecipeService;
    private final CookingSessionService cookingSessionService;

    public UserController(UserService userService, RecipeService recipeService,
                          FavoriteRecipeService favoriteRecipeService,CookingSessionService cookingSessionService) {
        this.userService = userService;
        this.recipeService = recipeService;
        this.favoriteRecipeService = favoriteRecipeService;
        this.cookingSessionService=cookingSessionService;
    }

    @GetMapping("/{id}")
    public UserProfileDTO getProfile(@PathVariable Long id) {
        return userService.getProfile(id);
    }

    @PutMapping("/{id}")
    public UserProfileDTO updateProfile(@AuthenticationPrincipal Jwt jwt,
                                        @PathVariable Long id,
                                        @Valid @RequestBody UpdateProfileDTO dto) {
        checkOwner(jwt, id);
        return userService.updateProfile(id, dto);
    }

    @PostMapping(value = "/{id}/profile-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserProfileDTO updateProfileImage(@AuthenticationPrincipal Jwt jwt,
                                             @PathVariable Long id,
                                             @RequestParam("file") MultipartFile file) {
        checkOwner(jwt, id);
        return userService.updateProfileImage(id, file);
    }

    @GetMapping("/{id}/profile-image")
    public ResponseEntity<byte[]> getProfileImage(@PathVariable Long id) {
        UserService.StoredImage image = userService.getProfileImage(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .body(image.data());
    }

    @GetMapping("/{id}/recipes")
    public Page<RecipeSummaryDTO> getUserRecipes(@PathVariable Long id,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        if (page < 0) throw new BadRequestException("Page mora biti 0 ili veći");
        if (size < 1 || size > 100) throw new BadRequestException("Size mora biti između 1 i 100");
        userService.getProfile(id); // baca NotFoundException ako korisnik ne postoji
        return recipeService.getRecipesByAuthor(id, page, size);
    }
    //omiljene vidi samo vlasnik profila, privatno
    @GetMapping("/{id}/favorites")
    public Page<RecipeSummaryDTO> getFavorites(@AuthenticationPrincipal Jwt jwt,
                                               @PathVariable Long id,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        if (page < 0) throw new BadRequestException("Page mora biti 0 ili veći");
        if (size < 1 || size > 100) throw new BadRequestException("Size mora biti između 1 i 100");
        checkOwner(jwt, id);
        return favoriteRecipeService.getFavorites(id, page, size);
    }

    @GetMapping("/{id}/recently-cooked")
    public Page<RecipeSummaryDTO> getRecentlyCooked(@AuthenticationPrincipal Jwt jwt,
                                                    @PathVariable Long id,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size) {
        if (page < 0) throw new BadRequestException("Page mora biti 0 ili veći");
        if (size < 1 || size > 100) throw new BadRequestException("Size mora biti između 1 i 100");
        checkOwner(jwt, id);
        return cookingSessionService.getRecentlyCooked(id, page, size);
    }

    private void checkOwner(Jwt jwt, Long profileId) {
        Number userId = jwt.getClaim("id");
        if (userId.longValue() != profileId) {
            throw new ForbiddenException("Možeš da menjaš samo svoj profil");
        }
    }
}