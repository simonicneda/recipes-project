package com.recipes.backend.service;

import com.recipes.backend.domain.User;
import com.recipes.backend.dto.ChangePasswordDTO;
import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PasswordService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));
        if (!passwordEncoder.matches(dto.currentPassword(), user.getPassword())) {
            throw new BadRequestException("Trenutna lozinka nije ispravna");
        }
        if (passwordEncoder.matches(dto.newPassword(), user.getPassword())) {
            throw new BadRequestException("Nova lozinka mora biti drugačija od stare");
        }
        user.setPassword(passwordEncoder.encode(dto.newPassword()));
    }
}