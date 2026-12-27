package com.recipes.backend.service;

import com.recipes.backend.domain.AccountToken;
import com.recipes.backend.domain.TokenType;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.RegisterDTO;
import com.recipes.backend.exceptions.ConflictException;
import com.recipes.backend.repository.AccountTokenRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.recipes.backend.dto.AvailabilityDTO;
import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.GoneException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class RegistrationService {

    private static final int ACTIVATION_HOURS = 24;

    private final UserRepository userRepository;
    private final AccountTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public RegistrationService(UserRepository userRepository, AccountTokenRepository tokenRepository,
                               PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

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

        String token = UUID.randomUUID().toString();
        tokenRepository.save(new AccountToken(token, user, TokenType.ACTIVATION,
                LocalDateTime.now().plusHours(ACTIVATION_HOURS)));
        emailService.sendActivationEmail(email, username, token);
    }

    @Transactional(noRollbackFor = GoneException.class)
    public void activate(String token) {
        AccountToken accountToken = tokenRepository.findByTokenAndType(token, TokenType.ACTIVATION)
                .orElseThrow(() -> new BadRequestException("Aktivacioni link nije ispravan"));
        User user = accountToken.getUser();

        // istekao link briše i neaktivan nalog, da korisnik može ponovo da se registruje
        if (accountToken.isExpired()) {
            tokenRepository.delete(accountToken);
            userRepository.delete(user);
            throw new GoneException("Aktivacioni link je istekao");
        }

        user.setEnabled(true);
        tokenRepository.delete(accountToken);
    }

    public AvailabilityDTO checkAvailability(String username, String email) {
        boolean usernameTaken = username != null && !username.isBlank()
                && userRepository.existsByUsernameIgnoreCase(username.trim());
        boolean emailTaken = email != null && !email.isBlank()
                && userRepository.existsByEmailIgnoreCase(email.trim());
        return new AvailabilityDTO(usernameTaken, emailTaken);
    }
}