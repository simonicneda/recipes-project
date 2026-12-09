package com.recipes.backend.configuration;

import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.User;
import com.recipes.backend.repository.RecipeRepository;
import com.recipes.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RecipeDataInitializer {

    @Bean
    CommandLineRunner initRecipes(RecipeRepository recipeRepository, UserRepository userRepository) {

        return args -> {

            //pronalazimo postojeceg korisnika ili kreiramo testnog
            User author;

            if (userRepository.count() == 0) {
                author = new User(
                        "sara_kuvarica",
                        "/avatars/korisnik1.jpg",
                        "Srbija",
                        "Volim domaću kuhinju."
                );

                author = userRepository.save(author);
            } else {
                author = userRepository.findAll().get(0);
            }

            //ubacujemo testni recept samo ako tabela nema recepte
            if (recipeRepository.count() == 0) {

                Recipe recipe = new Recipe();

                recipe.setName("Pasta sa paradajzom");
                recipe.setAuthor(author);
                recipe.setServings(2);
                recipe.setPreparationTime(25);
                recipe.setMainPhoto(
                        "https://example.com/pasta.jpg"
                );
                recipe.setStory(
                        "Jednostavan i ukusan domaći recept."
                );

                recipeRepository.save(recipe);

                System.out.println("Testni recept je sacuvan!");
            }
        };
    }
}
