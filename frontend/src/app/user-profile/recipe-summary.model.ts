export interface RecipeSummary {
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

export interface Page<T> {
    content: T[];
    number: number;
    size: number;
    totalElements: number;
    totalPages: number;
    first: boolean;
    last: boolean;
}