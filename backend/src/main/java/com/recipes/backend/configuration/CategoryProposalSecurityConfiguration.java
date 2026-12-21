package com.recipes.backend.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class CategoryProposalSecurityConfiguration {

    @Bean
    @Order(0)
    public SecurityFilterChain categoryProposalSecurityFilterChain(
            HttpSecurity http,
            JwtDecoder jwtDecoder,
            JwtAuthenticationConverter converter)
            throws Exception {

        http.securityMatcher(
                        "/api/category-proposals",
                        "/api/category-proposals/**")

                .authorizeHttpRequests(requests -> requests

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/category-proposals")
                        .hasRole("USER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/category-proposals/mine")
                        .hasRole("USER")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/category-proposals")
                        .hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/category-proposals/*")
                        .hasRole("ADMIN")
                        .anyRequest().denyAll()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .csrf(csrf -> csrf.disable())

                .oauth2ResourceServer(server ->
                        server.jwt(jwt ->
                                jwt.decoder(jwtDecoder)
                                        .jwtAuthenticationConverter(
                                                converter)));

        return http.build();
    }
}