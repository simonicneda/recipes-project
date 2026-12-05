package com.recipes.backend.service;

import com.recipes.backend.domain.User;
import com.recipes.backend.dto.UpdateProfileDTO;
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
        return toDto(findUser(id));
    }

    public UserProfileDTO updateProfile(Long id, UpdateProfileDTO dto) {
        User user = findUser(id);
        if (dto.profileImage() != null) {
            user.setProfileImage(dto.profileImage());
        }
        if (dto.region() != null) {
            user.setRegion(dto.region());
        }
        if (dto.bio() != null) {
            user.setBio(dto.bio());
        }
        return toDto(userRepository.save(user));
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));
    }

    private UserProfileDTO toDto(User user) {
        // recipeCount je 0 dok ne postoje recepti
        return new UserProfileDTO(user.getId(), user.getUsername(),
                user.getProfileImage(), user.getRegion(), user.getBio(), 0);
    }
}