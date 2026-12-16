export type RecipeTypeCategory = 'MEAL' | 'DISH' | 'DIET';

export interface RecipeType {
    id: number;
    name: string;
    category: RecipeTypeCategory;
}