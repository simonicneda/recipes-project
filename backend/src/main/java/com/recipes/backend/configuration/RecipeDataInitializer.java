package com.recipes.backend.configuration;

import com.recipes.backend.domain.*;
import com.recipes.backend.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;
import java.util.Set;

@Configuration
public class RecipeDataInitializer {

    @Bean
    @Order(2)
    CommandLineRunner initData(
            RecipeRepository recipeRepository,
            UserRepository userRepository,
            RecipeTypeRepository recipeTypeRepository,
            AllergenRepository allergenRepository,
            IngredientRepository ingredientRepository,
            IngredientCategoryRepository categoryRepository,
            RecipeRatingRepository ratingRepository) {

        return args -> {

            // Ne ubacujemo ponovo podatke ako vec postoje recepti.
            if (recipeRepository.count() > 0) {
                return;
            }

            // KORISNICI
            // Sara dobija 7 recepata, Marko 3.
            User author = userRepository.findByUsername("sara_kuvarica")
                    .orElseGet(() -> userRepository.save(
                            new User(
                                    "sara_kuvarica",
                                    "/avatars/korisnik1.jpg",
                                    "Srbija",
                                    "Volim domaću kuhinju."
                            )
                    ));

            User marko = userRepository.findByUsername("marko_kuvar")
                    .orElse(author);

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
            IngredientCategory spices = new IngredientCategory();
            spices.setName("Začini i dodaci");
            spices = categoryRepository.save(spices);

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
            createIngredient("So", spices, MeasurementUnit.GRAM,
                    IngredientType.GENERIC, Set.of(), ingredientRepository);
            createIngredient("Šećer", spices, MeasurementUnit.GRAM,
                    IngredientType.GENERIC, Set.of(), ingredientRepository);
            createIngredient("Ulje", spices, MeasurementUnit.MILLILITER,
                    IngredientType.GENERIC, Set.of(), ingredientRepository);
            createIngredient("Brašno", grains, MeasurementUnit.GRAM,
                    IngredientType.GENERIC, Set.of(gluten), ingredientRepository);
            createIngredient("Crni luk", vegetables, MeasurementUnit.PIECE,
                    IngredientType.GENERIC, Set.of(), ingredientRepository);
            createIngredient("Plazma keks", grains, MeasurementUnit.GRAM,
                    IngredientType.BRANDED, Set.of(gluten, milk), ingredientRepository);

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

            // ---------- SARINI RECEPTI (7) ----------

            // RECEPT 1 - PASTA
            Recipe pastaRecipe = new Recipe();
            pastaRecipe.setName("Pasta sa paradajzom");
            pastaRecipe.setAuthor(author);
            pastaRecipe.setMealType(lunch);
            pastaRecipe.setDishType(mainDish);
            pastaRecipe.setDietType(vegan);
            pastaRecipe.setServings(2);
            pastaRecipe.setPreparationTime(25);
            pastaRecipe.setMainPhoto("https://images.unsplash.com/photo-1473093295043-cdd812d0e601");
            pastaRecipe.setStory("Jednostavna pasta sa paradajzom.");

            Recipe cake = createRecipe("Čokoladni kolač", author, lunch, dessert, vegetarian,
                    6, 45, "https://images.unsplash.com/photo-1578985545062-69928b1d9587",
                    "Mekan čokoladni kolač.");

            Recipe fruitSalad = createRecipe("Voćna salata", author, breakfast, salad, vegan,
                    2, 10, "https://images.unsplash.com/photo-1608032643116-54b3f2d1407c?w=800",
                    "Brza voćna salata sa bananom.");

            Recipe tomatoSalad = createRecipe("Salata od paradajza", author, lunch, salad, vegan,
                    2, 10, "https://images.unsplash.com/photo-1512621776951-a57141f2eefd",
                    "Sveža salata od paradajza.");

            Recipe porridge = createRecipe("Kaša sa mlekom i bananom", author, breakfast, mainDish, vegetarian,
                    2, 15, "https://images.unsplash.com/photo-1528207776546-365bb710ee93",
                    "Topla kaša za doručak.");

            Recipe milkDessert = createRecipe("Mlečni desert sa bananom", author, dinner, dessert, vegetarian,
                    4, 20, "https://images.unsplash.com/photo-1578985545062-69928b1d9587",
                    "Lagan mlečni desert sa bananom.");

            Recipe paprikash = createRecipe("Pileći paprikaš", author, lunch, mainDish, glutenFree,
                    4, 50, "https://images.unsplash.com/photo-1473093295043-cdd812d0e601",
                    "Domaći paprikaš od piletine i paradajza.");

            // ---------- MARKOVI RECEPTI (3) ----------

            // RECEPT 2 - PALAČINKE
            Recipe pancakes = new Recipe();
            pancakes.setName("Palačinke sa bananom");
            pancakes.setAuthor(marko);
            pancakes.setMealType(breakfast);
            pancakes.setDishType(dessert);
            pancakes.setDietType(vegetarian);
            pancakes.setServings(4);
            pancakes.setPreparationTime(30);
            pancakes.setMainPhoto("https://images.unsplash.com/photo-1528207776546-365bb710ee93");
            pancakes.setStory("Domaće palačinke sa bananom.");

            // RECEPT 3 - SALATA
            Recipe chickenSalad = new Recipe();
            chickenSalad.setName("Salata sa piletinom");
            chickenSalad.setAuthor(marko);
            chickenSalad.setMealType(dinner);
            chickenSalad.setDishType(salad);
            chickenSalad.setDietType(glutenFree);
            chickenSalad.setServings(2);
            chickenSalad.setPreparationTime(20);
            chickenSalad.setMainPhoto("https://images.unsplash.com/photo-1512621776951-a57141f2eefd");
            chickenSalad.setStory("Sveža salata sa piletinom.");

            Recipe chickenTomato = createRecipe("Piletina sa paradajzom", marko, dinner, mainDish, glutenFree,
                    3, 40, "https://images.unsplash.com/photo-1473093295043-cdd812d0e601",
                    "Piletina u sosu od paradajza.");

            // SASTOJCI
            addIngredientToRecipe(pastaRecipe, pasta, BigDecimal.valueOf(200));
            addIngredientToRecipe(pastaRecipe, tomato, BigDecimal.valueOf(150));

            addIngredientToRecipe(pancakes, banana, BigDecimal.valueOf(2));
            addIngredientToRecipe(pancakes, milkIngredient, BigDecimal.valueOf(200));

            addIngredientToRecipe(chickenSalad, chicken, BigDecimal.valueOf(200));
            addIngredientToRecipe(chickenSalad, tomato, BigDecimal.valueOf(100));

            addIngredientToRecipe(cake, milkIngredient, BigDecimal.valueOf(250));

            addIngredientToRecipe(fruitSalad, banana, BigDecimal.valueOf(2));

            addIngredientToRecipe(tomatoSalad, tomato, BigDecimal.valueOf(300));

            addIngredientToRecipe(porridge, milkIngredient, BigDecimal.valueOf(300));
            addIngredientToRecipe(porridge, banana, BigDecimal.valueOf(1));

            addIngredientToRecipe(milkDessert, milkIngredient, BigDecimal.valueOf(400));
            addIngredientToRecipe(milkDessert, banana, BigDecimal.valueOf(2));

            addIngredientToRecipe(paprikash, chicken, BigDecimal.valueOf(500));
            addIngredientToRecipe(paprikash, tomato, BigDecimal.valueOf(200));

            addIngredientToRecipe(chickenTomato, chicken, BigDecimal.valueOf(300));
            addIngredientToRecipe(chickenTomato, tomato, BigDecimal.valueOf(150));
            // KORACI PRIPREME
            addStep(pastaRecipe, 1, "Kuvanje paste",
                    "Testeninu skuvaj u posoljenoj vodi prema uputstvu sa pakovanja.",
                    PreparationType.COOKING, 10);
            addStep(pastaRecipe, 2, "Sos od paradajza",
                    "Paradajz iseci na kockice i dinstaj na malo ulja dok se ne raspadne.",
                    PreparationType.STEWING, 10);
            addStep(pastaRecipe, 3, "Spajanje",
                    "Ocedi pastu, umešaj je u sos i posluži toplo.",
                    PreparationType.NO_HEAT, null);

            addStep(paprikash, 1, "Priprema piletine",
                    "Piletinu iseci na komade i posoli.",
                    PreparationType.NO_HEAT, null);
            addStep(paprikash, 2, "Prženje",
                    "Piletinu kratko proprži na ulju sa svih strana.",
                    PreparationType.FRYING, 10);
            addStep(paprikash, 3, "Krčkanje",
                    "Dodaj paradajz i malo vode, pa krčkaj na laganoj vatri dok meso ne omekša.",
                    PreparationType.STEWING, 35);

            addStep(pancakes, 1, "Testo",
                    "Umuti mleko sa brašnom i jajetom dok ne dobiješ glatko testo.",
                    PreparationType.NO_HEAT, null);
            addStep(pancakes, 2, "Pečenje palačinki",
                    "Peci palačinke u tiganju sa obe strane dok ne porumene.",
                    PreparationType.FRYING, 15);
            addStep(pancakes, 3, "Punjenje",
                    "Bananu iseci na kolutove, stavi u palačinke i urolaj ih.",
                    PreparationType.NO_HEAT, null);

            // CUVANJE
            recipeRepository.save(pastaRecipe);
            recipeRepository.save(cake);
            recipeRepository.save(fruitSalad);
            recipeRepository.save(tomatoSalad);
            recipeRepository.save(porridge);
            recipeRepository.save(milkDessert);
            recipeRepository.save(paprikash);

            recipeRepository.save(pancakes);
            recipeRepository.save(chickenSalad);
            recipeRepository.save(chickenTomato);

            // OCENE
            User ana = userRepository.findByUsername("ana_palacinka").orElseThrow();

            // Marko i Ana ocenjuju Sarine recepte
            addRating(ratingRepository, pastaRecipe, marko, 5);
            addRating(ratingRepository, pastaRecipe, ana, 4);
            addRating(ratingRepository, cake, marko, 5);
            addRating(ratingRepository, cake, ana, 5);
            addRating(ratingRepository, porridge, ana, 4);
            addRating(ratingRepository, paprikash, marko, 3);
            addRating(ratingRepository, paprikash, ana, 4);
            addRating(ratingRepository, fruitSalad, marko, 4);
            addRating(ratingRepository, fruitSalad, ana, 5);
            addRating(ratingRepository, tomatoSalad, marko, 3);
            addRating(ratingRepository, tomatoSalad, ana, 4);
            addRating(ratingRepository, milkDessert, marko, 5);
            addRating(ratingRepository, milkDessert, ana, 4);

            // Sara i Ana ocenjuju Markove recepte
            addRating(ratingRepository, pancakes, author, 5);
            addRating(ratingRepository, pancakes, ana, 5);
            addRating(ratingRepository, chickenTomato, author, 4);
            addRating(ratingRepository, chickenSalad, author, 4);
            addRating(ratingRepository, chickenSalad, ana, 3);

            System.out.println("Testni podaci su uspešno ubačeni!");
        };
    }
    private void createIngredient(
            String name,
            IngredientCategory category,
            MeasurementUnit unit,
            IngredientType type,
            Set<Allergen> allergens,
            IngredientRepository ingredientRepository) {

        Ingredient ingredient = new Ingredient();
        ingredient.setName(name);
        ingredient.setCategory(category);
        ingredient.setUnit(unit);
        ingredient.setType(type);
        ingredient.setAllergens(allergens);
        ingredientRepository.save(ingredient);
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

    private Recipe createRecipe(
            String name,
            User author,
            RecipeType mealType,
            RecipeType dishType,
            RecipeType dietType,
            int servings,
            int preparationTime,
            String photo,
            String story) {

        Recipe recipe = new Recipe();
        recipe.setName(name);
        recipe.setAuthor(author);
        recipe.setMealType(mealType);
        recipe.setDishType(dishType);
        recipe.setDietType(dietType);
        recipe.setServings(servings);
        recipe.setPreparationTime(preparationTime);
        recipe.setMainPhoto(photo);
        recipe.setStory(story);

        return recipe;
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

    private void addRating(RecipeRatingRepository repository, Recipe recipe, User user, int value) {
        RecipeRating rating = new RecipeRating();
        rating.setRecipe(recipe);
        rating.setUser(user);
        rating.setValue(value);
        repository.save(rating);
    }

    private void addStep(Recipe recipe, int number, String title,
                         String description, PreparationType type, Integer duration) {
        PreparationStep step = new PreparationStep();
        step.setStepNumber(number);
        step.setTitle(title);
        step.setDescription(description);
        step.setPreparationType(type);
        step.setDuration(duration);
        recipe.addPreparationStep(step);
    }

    @Bean
    @Order(3)
    CommandLineRunner initComments(
            CommentRepository commentRepository,
            UserRepository userRepository,
            RecipeRepository recipeRepository) {

        return args -> {

            if (commentRepository.count() > 0) {
                return;
            }

            User author = userRepository.findByUsername("sara_kuvarica").orElseThrow();

            Recipe recipe = recipeRepository.findAll().stream().findFirst().orElseThrow();

            Comment comment = new Comment();
            comment.setContent("Odličan recept, definitivno ću ga isprobati!");
            comment.setAuthor(author);
            comment.setRecipe(recipe);

            commentRepository.save(comment);

            System.out.println("Testni komentar je uspešno ubačen!");
        };
    }
}