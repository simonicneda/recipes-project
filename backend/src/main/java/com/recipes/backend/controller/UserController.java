package com.recipes.backend.controller;

import com.recipes.backend.dto.UpdateProfileDTO;
import com.recipes.backend.dto.UserProfileDTO;
import com.recipes.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public UserProfileDTO getProfile(@PathVariable Long id) {
        return userService.getProfile(id);
    }

    @PutMapping("/{id}")
    public UserProfileDTO updateProfile(@PathVariable Long id,
                                        @Valid @RequestBody UpdateProfileDTO dto) {
        return userService.updateProfile(id, dto);
    }
}