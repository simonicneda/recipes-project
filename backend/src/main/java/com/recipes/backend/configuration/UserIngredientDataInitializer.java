package com.recipes.backend.configuration;

import com.recipes.backend.domain.Ingredient;
import com.recipes.backend.domain.MeasurementUnit;
import com.recipes.backend.domain.User;
import com.recipes.backend.domain.UserIngredient;
import com.recipes.backend.repository.IngredientRepository;
import com.recipes.backend.repository.UserIngredientRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;
import java.time.LocalDate;
@Configuration
public class UserIngredientDataInitializer {
    @Bean
    @Order(4)
    CommandLineRunner initUserIngredients(
            UserRepository userRepository,
            IngredientRepository ingredientRepository,
            UserIngredientRepository userIngredientRepository) {

        return args -> {

            User user = userRepository.findById(1L)
                    .orElseThrow(() -> new RuntimeException(
                            "Korisnik sa ID 1 ne postoji."
                    ));

            addUserIngredient(
                    user, "Mleko", "Moja Kravica",
                    BigDecimal.valueOf(1000), MeasurementUnit.MILLILITER,
                    3, ingredientRepository, userIngredientRepository,false
            );

            addUserIngredient(
                    user, "Brašno", "Danubius",
                    BigDecimal.valueOf(500), MeasurementUnit.GRAM,
                    90, ingredientRepository, userIngredientRepository,false
            );

            addUserIngredient(
                    user, "Banana", null,
                    BigDecimal.valueOf(4), MeasurementUnit.PIECE,
                    2, ingredientRepository, userIngredientRepository,false
            );

            addUserIngredient(
                    user, "Piletina", "Perutnina Ptuj",
                    BigDecimal.valueOf(800), MeasurementUnit.GRAM,
                    5, ingredientRepository, userIngredientRepository,false
            );

            addUserIngredient(
                    user, "Testenina", "Barilla",
                    BigDecimal.valueOf(500), MeasurementUnit.GRAM,
                    180, ingredientRepository, userIngredientRepository,false
            );

            System.out.println("Evidencija namirnica je uspešno popunjena!");
        };
    }
    private void addUserIngredient(
            User user,
            String ingredientName,
            String brand,
            BigDecimal quantity,
            MeasurementUnit unit,
            int daysUntilExpiration,
            IngredientRepository ingredientRepository,
            UserIngredientRepository userIngredientRepository,boolean expirationNotificationSent) {

        Ingredient ingredient = ingredientRepository.findByName(ingredientName)
                .orElseThrow(() -> new RuntimeException(
                        "Namirnica ne postoji: " + ingredientName
                ));

        if (userIngredientRepository.existsByUser_IdAndIngredient_Id(
                user.getId(), ingredient.getId())) {
            return;
        }

        UserIngredient userIngredient = new UserIngredient();

        userIngredient.setUser(user);
        userIngredient.setIngredient(ingredient);
        userIngredient.setBrand(brand);
        userIngredient.setQuantity(quantity);
        userIngredient.setUnit(unit);
        userIngredient.setExpirationDate(
                LocalDate.now().plusDays(daysUntilExpiration)
        );
        userIngredient.setExpirationNotificationSent(expirationNotificationSent);

        userIngredientRepository.save(userIngredient);
    }
}
