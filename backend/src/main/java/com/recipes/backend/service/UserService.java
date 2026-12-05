package com.recipes.backend.service;

import com.recipes.backend.domain.User;
import com.recipes.backend.dto.UserProfileDTO;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserProfileDTO getProfile(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));
        // recipeCount je 0 dok ne postoje recepti
        return new UserProfileDTO(user.getId(), user.getUsername(),
                user.getProfileImage(), user.getRegion(), user.getBio(), 0);
    }
}