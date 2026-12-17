package com.recipes.backend.security;

import com.recipes.backend.domain.User;
import org.springframework.security.core.authority.AuthorityUtils;

public class UserFactory {

    public static SecurityUser create(User user) {
        return new SecurityUser(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.isEnabled(),
                // Spring očekuje uloge sa prefiksom ROLE_
                AuthorityUtils.createAuthorityList("ROLE_" + user.getRole().name())
        );
    }
}