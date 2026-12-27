package com.recipes.backend.service;

import com.recipes.backend.domain.User;
import com.recipes.backend.dto.RegisterDTO;
import com.recipes.backend.exceptions.ConflictException;
import com.recipes.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //kad se nalog napravi korisnik mora aktivirati mejlom inace ostaje neaktiviran
    @Transactional
    public void register(RegisterDTO dto) {
        String username = dto.username().trim();
        String email = dto.email().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Korisničko ime je zauzeto");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Mejl je već registrovan");
        }

        User user = new User(username, null, null, null);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(dto.password()));
        user.setEnabled(false);
        userRepository.save(user);
    }
}