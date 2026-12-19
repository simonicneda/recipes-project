package com.recipes.backend.configuration;

import com.recipes.backend.domain.User;
import com.recipes.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.recipes.backend.domain.Role;
@Configuration
public class DataInitializer {

    @Bean
    @Order(1)
    CommandLineRunner initUsers(UserRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() == 0) {
                // pravi se samo ako već ne postoji, pa nema duplikata
                if (repo.findByUsername("admin").isEmpty()) {
                    User admin = new User("admin", "/avatars/korisnik2.jpg", "Srbija", "Administrator aplikacije.");
                    admin.setRole(Role.ADMIN);
                    saveUser(repo, encoder, "admin@recepti.rs", true, admin);
                }
                saveUser(repo, encoder, "sara@recepti.rs", true,
                        new User("sara_kuvarica", "/avatars/korisnik1.jpg", "Srbija", "Volim domaću kuhinju."));
                saveUser(repo, encoder, "marko@recepti.rs", true,
                        new User("marko_kuvar", "/avatars/korisnik2.jpg", "Srbija", "Roštilj je moja strast."));
                saveUser(repo, encoder, "ana@recepti.rs", true,
                        new User("ana_palacinka", "/avatars/korisnik3.jpg", "Srbija", "Slatkiši su moj život."));
                // nije potvrdio mejl, pa ne može da se prijavi
                saveUser(repo, encoder, "novi@recepti.rs", false,
                        new User("novi_korisnik", "/avatars/korisnik3.jpg", "Srbija", "Tek sam se registrovao."));
            }
        };
    }

    // svi početni korisnici imaju istu lozinku za testiranje
    private void saveUser(UserRepository repo, PasswordEncoder encoder,
                          String email, boolean enabled, User user) {
        user.setEmail(email);
        user.setPassword(encoder.encode("Lozinka123!"));
        user.setEnabled(enabled);
        repo.save(user);
    }
}