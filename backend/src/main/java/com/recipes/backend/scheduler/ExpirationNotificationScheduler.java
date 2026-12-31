package com.recipes.backend.scheduler;

import com.recipes.backend.domain.UserIngredient;
import com.recipes.backend.repository.UserIngredientRepository;
import com.recipes.backend.service.NotificationService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpirationNotificationScheduler {

    private final UserIngredientRepository userIngredientRepository;
    private final NotificationService notificationService;

    public ExpirationNotificationScheduler(UserIngredientRepository userIngredientRepository, NotificationService notificationService) {
        this.userIngredientRepository = userIngredientRepository;
        this.notificationService = notificationService;
    }

    @Scheduled(cron = "0 0 8 * * *")
    public void checkExpirationDates() {
        LocalDate targetDate = LocalDate.now().plusDays(7);

        List<UserIngredient> ingredients = userIngredientRepository.findAllByExpirationDateAndExpirationNotificationSentFalse(targetDate);

        for (UserIngredient ingredient : ingredients) {
            String recipient = String.valueOf(ingredient.getUser().getId());

            String message = "Namirnici " + ingredient.getIngredient().getName() + " ističe rok trajanja za 7 dana (" +
                    ingredient.getExpirationDate() + ").";

            notificationService.createNotification(recipient, message);
            ingredient.setExpirationNotificationSent(true);
            userIngredientRepository.save(ingredient);
        }
    }
}
