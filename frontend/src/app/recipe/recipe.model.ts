import { IngredientType } from "../ingredient/ingredient.model";
import { PreparationType } from "./preparation-step";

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
  steps: RecipeStepDetails[];
  modification: boolean;
  originalRecipeId: number | null;
  originalRecipeName: string | null;
  changes: string | null;
}
export interface RecipeStepDetails {
  stepNumber: number;
  title: string;
  description: string;
  preparationType: PreparationType;
  duration: number | null;
  photos: string[];
}
// korak kako ga bek prima; nove slike idu posebno, u delu stepPhotos
export interface CreateRecipeStep {
  title: string;
  description: string;
  preparationType: PreparationType;
  duration: number | null;
  photoCount: number;
  existingPhotos: string[];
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
  steps: CreateRecipeStep[];
  originalRecipeId: number | null;
  changes: string | null;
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