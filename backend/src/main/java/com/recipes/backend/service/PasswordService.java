package com.recipes.backend.service;

import com.recipes.backend.domain.AccountToken;
import com.recipes.backend.domain.TokenType;
import com.recipes.backend.domain.User;
import com.recipes.backend.dto.ChangePasswordDTO;
import com.recipes.backend.exceptions.BadRequestException;
import com.recipes.backend.exceptions.NotFoundException;
import com.recipes.backend.repository.AccountTokenRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.recipes.backend.dto.ResetPasswordDTO;
import com.recipes.backend.exceptions.GoneException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PasswordService {

    private static final int RESET_HOURS = 1;

    private final UserRepository userRepository;
    private final AccountTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public PasswordService(UserRepository userRepository, AccountTokenRepository tokenRepository,
                           PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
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

    @Transactional(noRollbackFor = GoneException.class)
    public void resetPassword(ResetPasswordDTO dto) {
        AccountToken resetToken = tokenRepository.findByTokenAndType(dto.token(), TokenType.PASSWORD_RESET)
                .orElseThrow(() -> new BadRequestException("Link za reset nije ispravan"));
        if (resetToken.isExpired()) {
            tokenRepository.delete(resetToken);
            throw new GoneException("Link za reset je istekao");
        }
        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(dto.newPassword()));
        tokenRepository.delete(resetToken);
    }
    @Transactional
    public void requestReset(String email) {
        userRepository.findByEmailIgnoreCase(email.trim())
                .filter(User::isEnabled)
                .ifPresent(this::sendResetLink);
    }

    private void sendResetLink(User user) {
        tokenRepository.deleteByUserIdAndType(user.getId(), TokenType.PASSWORD_RESET);

        String token = UUID.randomUUID().toString();
        tokenRepository.save(new AccountToken(token, user, TokenType.PASSWORD_RESET,
                LocalDateTime.now().plusHours(RESET_HOURS)));
        emailService.sendPasswordResetEmail(user.getEmail(), user.getUsername(), token);
    }
}