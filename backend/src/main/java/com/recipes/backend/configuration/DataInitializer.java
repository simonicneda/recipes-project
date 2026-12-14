package com.recipes.backend.configuration;

import com.recipes.backend.domain.User;
import com.recipes.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class DataInitializer {
    @Bean
    @Order(1)
    CommandLineRunner initUsers(UserRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new User("sara_kuvarica", "/avatars/korisnik1.jpg", "Srbija", "Volim domaću kuhinju."));
                repo.save(new User("marko_kuvar", "/avatars/korisnik2.jpg", "Srbija", "Roštilj je moja strast."));
                repo.save(new User("ana_palacinka", "/avatars/korisnik3.jpg", "Srbija", "Slatkiši su moj život."));
            }
        };
    }
}