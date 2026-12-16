package com.recipes.backend.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class NotificationSecurityConfiguration {

    @Bean
    @Order(1)
    public SecurityFilterChain notificationSecurityFilterChain(
            HttpSecurity http,
            OpaqueTokenIntrospector introspector) throws Exception {

        http.securityMatcher(
                        "/api/notifications",
                        "/api/notifications/**")
                .authorizeHttpRequests(requests ->
                        requests.anyRequest()
                                .hasAnyRole("USER", "ADMIN"))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .oauth2ResourceServer(server ->
                        server.opaqueToken(token ->
                                token.introspector(introspector)));

        return http.build();
    }
}