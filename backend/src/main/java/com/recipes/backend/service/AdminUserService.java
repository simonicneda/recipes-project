package com.recipes.backend.service;

import com.recipes.backend.domain.Role;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.AdminUserDTO;
import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AdminUserDTO> getUsers() {
        return userRepository.findAll(Sort.by("id")).stream()
                .map(this::toDTO)
                .toList();
    }

    @Transactional
    public AdminUserDTO assignAdminRole(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));

        if (!user.isEnabled()) {
            throw new BadRequestException("Nalog korisnika nije aktiviran");
        }
        if (user.getRole() == Role.ADMIN) {
            throw new BadRequestException("Korisnik je već administrator");
        }

        user.setRole(Role.ADMIN);
        return toDTO(userRepository.save(user));
    }

    private AdminUserDTO toDTO(User user) {
        return new AdminUserDTO(user.getId(), user.getUsername(),
                user.getEmail(), user.getRole(), user.isEnabled());
    }
}