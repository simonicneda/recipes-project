package com.recipes.backend.specification;

import com.recipes.backend.domain.Recipe;
import org.springframework.data.jpa.domain.Specification;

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
}
