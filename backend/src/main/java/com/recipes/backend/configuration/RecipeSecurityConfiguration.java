package com.recipes.backend.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.cors.CorsConfiguration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
@Configuration
public class RecipeSecurityConfiguration {

    // proverava potpis i rok tokena, istim kljucem kojim ga TokenUtils potpisuje
    @Bean
    public JwtDecoder jwtDecoder(@Value("${token.secret}") String secret) {
        SecretKey key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
    }

    // ovi zahtevi traže prijavljenog korisnika, pregled recepata i profila ostaje javan
    @Bean
    @Order(2)
    public SecurityFilterChain recipeSecurityFilterChain(
            HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
        PathPatternRequestMatcher.Builder path = PathPatternRequestMatcher.withDefaults();

        http.securityMatcher(new OrRequestMatcher(
                        path.matcher(HttpMethod.POST, "/api/recipes"),
                        path.matcher(HttpMethod.PUT, "/api/users/{id}"),
                        path.matcher(HttpMethod.PUT, "/api/recipes/{id}"),
                        path.matcher(HttpMethod.DELETE, "/api/recipes/{id}"),
                        path.matcher(HttpMethod.POST, "/api/users/{id}/profile-image"),
                        path.matcher(HttpMethod.GET, "/api/recipes/{id}/favorite"),
                        path.matcher(HttpMethod.PUT, "/api/recipes/{id}/favorite"),
                        path.matcher(HttpMethod.DELETE, "/api/recipes/{id}/favorite"),
                        path.matcher(HttpMethod.GET, "/api/users/{id}/favorites"),
                        path.matcher(HttpMethod.POST, "/api/recipes/{id}/cooking"),
                        path.matcher(HttpMethod.GET, "/api/users/{id}/recently-cooked")))
                .authorizeHttpRequests(requests -> requests.anyRequest().authenticated())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(request -> frontendCors()))
                .oauth2ResourceServer(server -> server.jwt(jwt -> jwt.decoder(jwtDecoder)));

        return http.build();
    }

    // da front moze da procita i odgovor 401
    private CorsConfiguration frontendCors() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of("http://localhost:4200"));
        cors.addAllowedMethod("*");
        cors.addAllowedHeader("*");
        return cors;
    }
}