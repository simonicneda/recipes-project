import { RecipeIngredient } from "../ingredient/recipe-ingredient";

export interface Recipe {
  id: number;
  name: string;
  author: string;
  mealType: string;
  dishType: string;
  dietType: string;
  servings: number;
  preparationTime: number;
  mainPhoto: string;
  allergens: string[];
  averageRating: number;
  ratingCount: number;
}
export interface CreateRecipeIngredient {
  ingredientId: number;
  quantity?: number;
  unit: string;
}
export interface CreateRecipe {
  name: string;
  mealTypeId: number;
  dishTypeId: number;
  dietTypeId: number;
  servings: number;
  preparationTime: number;
  ingredients: CreateRecipeIngredient[];
}
export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  numberOfElements: number;
  empty: boolean;
}