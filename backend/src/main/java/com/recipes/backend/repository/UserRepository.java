package com.recipes.backend.repository;

import com.recipes.backend.domain.Role;
import com.recipes.backend.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
        Optional<User> findByUsername(String username);
        Optional<User> findByUsernameOrEmail(String username, String email);
        List<User> findByRole(Role role);
        boolean existsByUsernameIgnoreCase(String username);
        boolean existsByEmailIgnoreCase(String email);
        Optional<User> findByEmailIgnoreCase(String email);
}