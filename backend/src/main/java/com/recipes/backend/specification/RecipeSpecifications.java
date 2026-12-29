package com.recipes.backend.specification;

import com.recipes.backend.domain.Allergen;
import com.recipes.backend.domain.Ingredient;
import com.recipes.backend.domain.Recipe;
import com.recipes.backend.domain.RecipeIngredient;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Locale;

public class RecipeSpecifications {
    public static Specification<Recipe> hasName(String name){
        return (root,query,cb)->{
            if(name==null || name.trim().isEmpty()){
                return null;
            }
            return cb.like(cb.lower(root.get("name")),"%"+name.trim().toLowerCase()+"%");
        };
    }

    public static Specification<Recipe> hasMealType(Long mealTypeId){
        return (root,query,cb)->{
            if(mealTypeId==null){
                return null;
            }
            return cb.equal(root.join("mealType").get("id"),mealTypeId);
        };
    }

    public static Specification<Recipe> hasDishType(Long dishTypeId){
        return (root,query,cb)->{
            if(dishTypeId==null){
                return null;
            }
            return cb.equal(root.join("dishType").get("id"),dishTypeId);
        };
    }

    public static Specification<Recipe> hasDietType(Long dietTypeId){
        return (root,query,cb)->{
            if(dietTypeId==null){
                return null;
            }
            return cb.equal(root.join("dietType").get("id"),dietTypeId);
        };
    }
    public static Specification<Recipe> hasMinPreparationTime(Integer minTime){
        return (root,query,cb)->{
            if(minTime==null){
                return null;
            }
            return cb.greaterThanOrEqualTo(root.get("preparationTime"),minTime);
        };
    }
    public static Specification<Recipe> hasMaxPreparationTime(Integer maxTime){
        return (root,query,cb)->{
            if(maxTime==null){
                return null;
            }
            return cb.lessThanOrEqualTo(root.get("preparationTime"),maxTime);
        };
    }

    public static Specification<Recipe> excludeAllergens(List<Long> allergenIds){
        return (root, query, criteriaBuilder) -> {
            if (allergenIds == null || allergenIds.isEmpty()) {
                return null;
            }

            Subquery<Long> subquery=query.subquery(Long.class);

            Root<RecipeIngredient> recipeIngredient=subquery.from(RecipeIngredient.class);
            Join<RecipeIngredient,Recipe> recipe=recipeIngredient.join("recipe");
            Join<RecipeIngredient, Ingredient> ingredient=recipeIngredient.join("ingredient");
            Join<Ingredient, Allergen> allergen = ingredient.join("allergens");

            subquery.select(recipe.get("id")).where(criteriaBuilder.
                    equal(recipe.get("id"),root.get("id")),allergen.get("id").in(allergenIds));

            return criteriaBuilder.not(criteriaBuilder.exists(subquery));
        };


    }
    public static Specification<Recipe> hasAvailableIngredients(List<Long> ingredientIds, Integer maxMissingIngredients) {

        return (root, query, cb) -> {
            if (ingredientIds == null || ingredientIds.isEmpty()) {
                return null;
            }

            //proveravamo da recept ima sastojke
            Subquery<Long> existsSubquery = query.subquery(Long.class);
            Root<RecipeIngredient> existsRoot = existsSubquery.from(RecipeIngredient.class);
            existsSubquery.select(existsRoot.get("id"))
                    .where(cb.equal(existsRoot.get("recipe").get("id"),
                            root.get("id")
                    ));

            //brojimo sastojke recepta koji nisu medju izabranim namirnicama
            Subquery<Long> missingSubquery = query.subquery(Long.class);
            Root<RecipeIngredient> missingRoot = missingSubquery.from(RecipeIngredient.class);
            missingSubquery.select(cb.countDistinct(missingRoot.get("ingredient").get("id"))
            ).where(cb.equal(missingRoot.get("recipe").get("id"), root.get("id")),
                    cb.not(missingRoot.get("ingredient").get("id").in(ingredientIds))
            );

            int allowedMissing = maxMissingIngredients == null ? 0 : maxMissingIngredients;

            return cb.and(cb.exists(existsSubquery),
                    cb.le(missingSubquery, (long) allowedMissing)
            );
        };
    }
}
