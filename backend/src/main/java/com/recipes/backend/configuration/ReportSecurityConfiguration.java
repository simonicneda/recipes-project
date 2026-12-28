package com.recipes.backend.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import java.util.List;

@Configuration
public class ReportSecurityConfiguration {

    @Bean
    @Order(1)
    public SecurityFilterChain reportSecurityFilterChain(
            HttpSecurity http,
            JwtDecoder jwtDecoder,
            JwtAuthenticationConverter converter) throws Exception {

        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:4200"));
        cors.addAllowedMethod("*");
        cors.addAllowedHeader("*");

        http.securityMatcher("/api/reports/**")
                .cors(c -> c.configurationSource(request -> cors))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers("/api/reports/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/reports/*/accept").hasRole("ADMIN")
                        .requestMatchers("/api/reports/*/reject").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .csrf(csrf -> csrf.disable())
                .oauth2ResourceServer(server -> server.jwt(jwt ->
                        jwt.decoder(jwtDecoder)
                                .jwtAuthenticationConverter(converter)));

        return http.build();
    }
}
