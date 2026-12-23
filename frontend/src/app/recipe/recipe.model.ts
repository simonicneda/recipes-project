import { IngredientType } from "../ingredient/ingredient.model";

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
export interface RecipeIngredientDetails {
  ingredientId: number;
  name: string;
  type: IngredientType;
  quantity: number | null;
  allergenIds: number[];
  unit: string | null;
}
export interface RecipeOrigin {
  country: string | null;
  region: string | null;
  city: string | null;
}
// sve što ima kartica recepta, plus podaci za stranicu recepta
export interface RecipeDetails extends Recipe {
  authorId: number;
  mealTypeId: number;
  dishTypeId: number;
  dietTypeId: number;
  ingredients: RecipeIngredientDetails[];
  additionalPhotos: string[];
  videoUrl: string | null;
  story: string | null;
  origin: RecipeOrigin | null;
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
  videoUrl: string | null;
  story: string | null;
  origin: RecipeOrigin | null;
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