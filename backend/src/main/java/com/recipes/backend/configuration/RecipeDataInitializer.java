
package com.recipes.backend.configuration;

import com.recipes.backend.domain.*;
import com.recipes.backend.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.Set;

@Configuration
public class RecipeDataInitializer {

    @Bean
    CommandLineRunner initData(
            RecipeRepository recipeRepository,
            UserRepository userRepository,
            RecipeTypeRepository recipeTypeRepository,
            AllergenRepository allergenRepository,
            IngredientRepository ingredientRepository,
            IngredientCategoryRepository categoryRepository) {

        return args -> {

            // Ne ubacujemo ponovo podatke ako vec postoje recepti.
            if (recipeRepository.count() > 0) {
                return;
            }

            // KORISNIK
            User author = userRepository.findAll().stream()
                    .findFirst()
                    .orElseGet(() -> userRepository.save(
                            new User(
                                    "sara_kuvarica",
                                    "/avatars/korisnik1.jpg",
                                    "Srbija",
                                    "Volim domaću kuhinju."
                            )
                    ));

            // ALERGENI
            Allergen gluten = new Allergen();
            gluten.setName("Gluten");
            gluten = allergenRepository.save(gluten);

            Allergen milk = new Allergen();
            milk.setName("Mleko");
            milk = allergenRepository.save(milk);

            Allergen peanuts = new Allergen();
            peanuts.setName("Kikiriki");
            peanuts = allergenRepository.save(peanuts);

            // KATEGORIJE NAMIRNICA
            IngredientCategory vegetables = new IngredientCategory();
            vegetables.setName("Povrće");
            vegetables = categoryRepository.save(vegetables);

            IngredientCategory meat = new IngredientCategory();
            meat.setName("Meso");
            meat = categoryRepository.save(meat);

            IngredientCategory grains = new IngredientCategory();
            grains.setName("Žitarice");
            grains = categoryRepository.save(grains);

            IngredientCategory dairy = new IngredientCategory();
            dairy.setName("Mlečni proizvodi");
            dairy = categoryRepository.save(dairy);

            IngredientCategory fruits = new IngredientCategory();
            fruits.setName("Voće");
            fruits = categoryRepository.save(fruits);

            // NAMIRNICE
            Ingredient tomato = new Ingredient();
            tomato.setName("Paradajz");
            tomato.setCategory(vegetables);
            tomato.setUnit(MeasurementUnit.GRAM);
            tomato.setType(IngredientType.GENERIC);
            ingredientRepository.save(tomato);

            Ingredient chicken = new Ingredient();
            chicken.setName("Piletina");
            chicken.setCategory(meat);
            chicken.setUnit(MeasurementUnit.GRAM);
            chicken.setType(IngredientType.GENERIC);
            ingredientRepository.save(chicken);

            Ingredient pasta = new Ingredient();
            pasta.setName("Testenina");
            pasta.setCategory(grains);
            pasta.setUnit(MeasurementUnit.GRAM);
            pasta.setType(IngredientType.GENERIC);
            pasta.setAllergens(Set.of(gluten));
            ingredientRepository.save(pasta);

            Ingredient milkIngredient = new Ingredient();
            milkIngredient.setName("Mleko");
            milkIngredient.setCategory(dairy);
            milkIngredient.setUnit(MeasurementUnit.MILLILITER);
            milkIngredient.setType(IngredientType.GENERIC);
            milkIngredient.setAllergens(Set.of(milk));
            ingredientRepository.save(milkIngredient);

            Ingredient banana = new Ingredient();
            banana.setName("Banana");
            banana.setCategory(fruits);
            banana.setUnit(MeasurementUnit.PIECE);
            banana.setType(IngredientType.GENERIC);
            ingredientRepository.save(banana);

            // TIPOVI RECEPATA
            RecipeType breakfast = createType(
                    "Doručak", RecipeTypeCategory.MEAL, recipeTypeRepository);

            RecipeType lunch = createType(
                    "Ručak", RecipeTypeCategory.MEAL, recipeTypeRepository);

            RecipeType dinner = createType(
                    "Večera", RecipeTypeCategory.MEAL, recipeTypeRepository);

            RecipeType mainDish = createType(
                    "Glavno jelo", RecipeTypeCategory.DISH, recipeTypeRepository);

            RecipeType salad = createType(
                    "Salata", RecipeTypeCategory.DISH, recipeTypeRepository);

            RecipeType dessert = createType(
                    "Desert", RecipeTypeCategory.DISH, recipeTypeRepository);

            RecipeType vegan = createType(
                    "Posno", RecipeTypeCategory.DIET, recipeTypeRepository);

            RecipeType vegetarian = createType(
                    "Vegetarijansko", RecipeTypeCategory.DIET, recipeTypeRepository);

            RecipeType glutenFree = createType(
                    "Bez glutena", RecipeTypeCategory.DIET, recipeTypeRepository);

            // RECEPT 1 - PASTA
            Recipe pastaRecipe = new Recipe();
            pastaRecipe.setName("Pasta sa paradajzom");
            pastaRecipe.setAuthor(author);
            pastaRecipe.setMealType(lunch);
            pastaRecipe.setDishType(mainDish);
            pastaRecipe.setDietType(vegan);
            pastaRecipe.setServings(2);
            pastaRecipe.setPreparationTime(25);
            pastaRecipe.setMainPhoto("https://example.com/pasta.jpg");
            pastaRecipe.setStory("Jednostavna pasta sa paradajzom.");

            // RECEPT 2 - PALAČINKE
            Recipe pancakes = new Recipe();
            pancakes.setName("Palačinke sa bananom");
            pancakes.setAuthor(author);
            pancakes.setMealType(breakfast);
            pancakes.setDishType(dessert);
            pancakes.setDietType(vegetarian);
            pancakes.setServings(4);
            pancakes.setPreparationTime(30);
            pancakes.setMainPhoto("https://example.com/pancakes.jpg");
            pancakes.setStory("Domaće palačinke sa bananom.");

            // RECEPT 3 - SALATA
            Recipe chickenSalad = new Recipe();
            chickenSalad.setName("Salata sa piletinom");
            chickenSalad.setAuthor(author);
            chickenSalad.setMealType(dinner);
            chickenSalad.setDishType(salad);
            chickenSalad.setDietType(glutenFree);
            chickenSalad.setServings(2);
            chickenSalad.setPreparationTime(20);
            chickenSalad.setMainPhoto("https://example.com/salad.jpg");
            chickenSalad.setStory("Sveža salata sa piletinom.");


            addIngredientToRecipe(pastaRecipe, pasta, BigDecimal.valueOf(200));
            addIngredientToRecipe(pastaRecipe, tomato, BigDecimal.valueOf(150));

            addIngredientToRecipe(pancakes, banana, BigDecimal.valueOf(2));
            addIngredientToRecipe(pancakes, milkIngredient, BigDecimal.valueOf(200));

            addIngredientToRecipe(chickenSalad, chicken, BigDecimal.valueOf(200));
            addIngredientToRecipe(chickenSalad, tomato, BigDecimal.valueOf(100));

            recipeRepository.save(pastaRecipe);
            recipeRepository.save(pancakes);
            recipeRepository.save(chickenSalad);

            System.out.println("Testni podaci su uspešno ubačeni!");
        };
    }

    private RecipeType createType(
            String name,
            RecipeTypeCategory category,
            RecipeTypeRepository repository) {

        RecipeType type = new RecipeType();
        type.setName(name);
        type.setCategory(category);

        return repository.save(type);
    }
    private void addIngredientToRecipe(
            Recipe recipe,
            Ingredient ingredient,
            BigDecimal quantity
    ) {
        RecipeIngredient recipeIngredient =
                new RecipeIngredient(ingredient, quantity);

        recipeIngredient.setRecipe(recipe);

        recipe.getIngredients().add(recipeIngredient);
    }
}
