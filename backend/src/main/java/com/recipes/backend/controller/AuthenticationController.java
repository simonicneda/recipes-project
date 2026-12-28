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
import com.recipes.backend.security.TokenUtils;
import com.recipes.backend.dto.RefreshTokenDTO;
import com.recipes.backend.service.RefreshTokenService;
import com.recipes.backend.dto.RegisterDTO;
import com.recipes.backend.service.RegistrationService;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.recipes.backend.dto.ActivationDTO;
import com.recipes.backend.dto.AvailabilityDTO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.recipes.backend.dto.ForgotPasswordDTO;
import com.recipes.backend.service.PasswordService;
import com.recipes.backend.dto.ResetPasswordDTO;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final TokenUtils tokenUtils;
    private final RefreshTokenService refreshTokenService;
    private final RegistrationService registrationService;
    private final PasswordService passwordService;

    public AuthenticationController(AuthenticationManager authenticationManager,
                                    UserRepository userRepository,
                                    TokenUtils tokenUtils,
                                    RefreshTokenService refreshTokenService,RegistrationService registrationService,PasswordService passwordService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.tokenUtils = tokenUtils;
        this.refreshTokenService = refreshTokenService;
        this.registrationService=registrationService;
        this.passwordService = passwordService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterDTO dto) {
        registrationService.register(dto);
    }

    @PostMapping("/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activate(@Valid @RequestBody ActivationDTO dto) {
        registrationService.activate(dto.token());
    }

    @GetMapping("/availability")
    public AvailabilityDTO checkAvailability(@RequestParam(required = false) String username,
                                             @RequestParam(required = false) String email) {
        return registrationService.checkAvailability(username, email);
    }
    @PostMapping("/login")
    public LoginResponseDTO login(@Valid @RequestBody LoginDTO dto) {
        try {
            // ovde se nalazi korisnik i uporedjuju se lozinke
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.username(), dto.password()));

            SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
            User user = userRepository.findById(securityUser.getId())
                    .orElseThrow(() -> new NotFoundException("Korisnik ne postoji"));

            return createResponse(user, refreshTokenService.create(user));
        } catch (BadCredentialsException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Pogrešno korisničko ime ili lozinka");
        } catch (DisabledException e) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Nalog nije aktiviran");
        }
    }


    @PostMapping("/refresh")
    public LoginResponseDTO refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        User user = refreshTokenService.findUser(dto.refreshToken());
        return createResponse(user, dto.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshTokenDTO dto) {
        refreshTokenService.revoke(dto.refreshToken());
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void forgotPassword(@Valid @RequestBody ForgotPasswordDTO dto) {
        passwordService.requestReset(dto.email());
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        passwordService.resetPassword(dto);
    }

    private LoginResponseDTO createResponse(User user, String refreshToken) {
        return new LoginResponseDTO(tokenUtils.generateToken(user), refreshToken,
                user.getId(), user.getUsername(), user.getRole());
    }
}