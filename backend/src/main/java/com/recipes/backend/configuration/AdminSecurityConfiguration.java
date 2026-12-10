package com.recipes.backend.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DefaultOAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.server.resource.introspection.BadOpaqueTokenException;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

@Configuration
public class AdminSecurityConfiguration {

    @Bean
    public SecurityFilterChain adminSecurityFilterChain(
            HttpSecurity http, OpaqueTokenIntrospector introspector) throws Exception {
        http.securityMatcher("/api/admin", "/api/admin/**")
                .authorizeHttpRequests(requests -> requests.anyRequest().hasRole("ADMIN"))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .oauth2ResourceServer(server ->
                        server.opaqueToken(token -> token.introspector(introspector)));

        return http.build();
    }

    @Bean
    public OpaqueTokenIntrospector localAdminTokenIntrospector(
            @Value("${RECIPES_LOCAL_ADMIN_TOKEN:}") String adminToken,
            @Value("${RECIPES_LOCAL_USER_TOKEN:}") String userToken) {
        if (!adminToken.isEmpty() && adminToken.equals(userToken)) {
            throw new IllegalStateException("Lokalni tokeni moraju biti različiti.");
        }

        return token -> {
            if (matchesToken(token, adminToken)) {
                return new DefaultOAuth2AuthenticatedPrincipal(
                        Map.of("sub", "local-admin"),
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
            }

            if (matchesToken(token, userToken)) {
                return new DefaultOAuth2AuthenticatedPrincipal(
                        Map.of("sub", "local-user"),
                        List.of(new SimpleGrantedAuthority("ROLE_USER")));
            }

            throw new BadOpaqueTokenException("Token nije važeći.");
        };
    }

    private boolean matchesToken(String actual, String expected) {
        return expected.length() >= 32
                && MessageDigest.isEqual(
                actual.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8));
    }
}