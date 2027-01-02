export interface UserIngredient {
  id: number;
  ingredientId: number;
  name: string;
  brand: string | null;
  quantity: number | null;
  unit: string | null;
  expirationDate: string | null;
}
export interface AddUserIngredient {
  userId: number;
  ingredientId: number;
  name: string;
  brand: string | null;
  quantity: number | null;
  unit: string | null;
  expirationDate: string | null;
}