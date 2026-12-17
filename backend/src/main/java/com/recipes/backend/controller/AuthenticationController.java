package com.recipes.backend.controller;

import com.recipes.backend.domain.User;
import com.recipes.backend.dto.LoginDTO;
import com.recipes.backend.dto.LoginResponseDTO;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.UserRepository;
import com.recipes.backend.security.SecurityUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;

    public AuthenticationController(AuthenticationManager authenticationManager,
                                    UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginDTO dto) {
        try {
            // ovde Spring nadje korisnika i uporedi lozinke
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.username(), dto.password()));

            SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
            User user = userRepository.findById(securityUser.getId())
                    .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));

            return new LoginResponseDTO(user.getId(), user.getUsername(), user.getRole());
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Pogrešno korisničko ime ili lozinka");
        } catch (DisabledException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Nalog nije aktiviran");
        }
    }
}