package com.recipes.backend.configuration;

import com.recipes.backend.service.NotificationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("notification-test")
public class NotificationDataInitializer {

    @Bean
    public CommandLineRunner initNotifications(
            NotificationService notificationService) {

        return args -> {

            notificationService.createNotification(
                    "local-user",
                    "Vaš recept je uspešno objavljen."
            );

            notificationService.createNotification(
                    "local-user",
                    "Dobili ste novi komentar na recept."
            );

            notificationService.createNotification(
                    "local-admin",
                    "Pristigla je nova prijava recepta."
            );
        };
    }
}