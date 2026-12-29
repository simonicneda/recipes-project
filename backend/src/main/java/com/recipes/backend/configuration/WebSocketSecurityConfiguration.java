package com.recipes.backend.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class WebSocketSecurityConfiguration {

    @Bean
    @Order(0)
    public SecurityFilterChain webSocketSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http.securityMatcher("/ws/notifications")
                .authorizeHttpRequests(requests ->
                        requests.anyRequest().permitAll())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ));

        return http.build();
    }
}