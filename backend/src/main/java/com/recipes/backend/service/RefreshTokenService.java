package com.recipes.backend.service;

import com.recipes.backend.domain.RefreshToken;
import com.recipes.backend.domain.User;
import com.recipes.backend.exceptions.UnauthorizedException;
import com.recipes.backend.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final long expiration;
    private final SecureRandom random = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                               @Value("${refresh-token.expiration}") long expiration) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.expiration = expiration;
    }

    //napravi nasumican token, u bazu upise hash a korisniku vrati pravi
    public String create(User user) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(expiration);
        refreshTokenRepository.save(new RefreshToken(hash(token), user, expiresAt));
        return token;
    }

    public User findUser(String token) {
        RefreshToken saved = refreshTokenRepository.findByTokenHash(hash(token))
                .orElseThrow(() -> new UnauthorizedException("Refresh token nije važeći"));

        if (saved.getExpiresAt().isBefore(LocalDateTime.now()) || !saved.getUser().isEnabled()) {
            throw new UnauthorizedException("Refresh token nije važeći");
        }
        return saved.getUser();
    }

    @Transactional
    public void revoke(String token) {
        refreshTokenRepository.deleteByTokenHash(hash(token));
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 nije dostupan", e);
        }
    }
}