package com.recipes.backend.repository;

import com.recipes.backend.domain.AccountToken;
import com.recipes.backend.domain.TokenType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountTokenRepository extends JpaRepository<AccountToken, Long> {

    Optional<AccountToken> findByTokenAndType(String token, TokenType type);
    void deleteByUserIdAndType(Long userId, TokenType type);
}