import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../env/environment';
import { CreateRecipe, Recipe, RecipeDetails, PageResponse } from './recipe.model';
@Injectable({
  providedIn: 'root'
})
export class RecipeService {

  private readonly apiUrl = 'http://localhost:8080/api/recipes';

  constructor(private http: HttpClient) { }
  createRecipe(recipe: CreateRecipe, photo: File | null, additionalPhotos: File[], stepPhotos: File[]): Observable<Recipe> {
    const formData = this.toFormData(recipe, photo, additionalPhotos, stepPhotos);
    return this.http.post<Recipe>(this.apiUrl, formData);
  }

  // fotografije nisu obavezne, ako se ne pošalju ostaju stare
  updateRecipe(id: number, recipe: CreateRecipe, photo: File | null, additionalPhotos: File[],
    stepPhotos: File[]): Observable<RecipeDetails> {
    const formData = this.toFormData(recipe, photo, additionalPhotos, stepPhotos);
    return this.http.put<RecipeDetails>(`${this.apiUrl}/${id}`, formData);
  }

  // recept ide kao JSON, a fotografije kao fajlovi
  private toFormData(recipe: CreateRecipe, photo: File | null, additionalPhotos: File[], stepPhotos: File[]): FormData {
    const formData = new FormData();
    formData.append('recipe', new Blob([JSON.stringify(recipe)], { type: 'application/json' }));
    if (photo) {
      formData.append('photo', photo);
    }
    for (const file of additionalPhotos) {
      formData.append('additionalPhotos', file);
    }
    // slike svih koraka redom; bek ih deli prema photoCount svakog koraka
    for (const file of stepPhotos) {
      formData.append('stepPhotos', file);
    }
    return formData;
  }
  deleteRecipe(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
  // /api/... slike dolaze sa beka, a ostale vec imaju punu adresu
  getRecipe(id: number): Observable<RecipeDetails> {
    return this.http.get<RecipeDetails>(`${this.apiUrl}/${id}`);
  }

  getModifications(id: number, page: number = 0, size: number = 6): Observable<PageResponse<Recipe>> {
    return this.http.get<PageResponse<Recipe>>(`${this.apiUrl}/${id}/modifications`, { params: { page, size } });
  }
  // /api/... slike dolaze sa beka, a ostale vec imaju punu adresu
  imageUrl(path: string): string {
    return path.startsWith('/api') ? `${environment.apiHost}${path}` : path;
  }

  getPopularRecipes(page: number = 0, size: number = 8): Observable<PageResponse<Recipe>> {
    return this.http.get<PageResponse<Recipe>>(this.apiUrl + '/popular',
      { params: { page, size } }
    );
  }

  getLatestRecipes(page: number = 0, size: number = 8): Observable<PageResponse<Recipe>> {
    return this.http.get<PageResponse<Recipe>>(this.apiUrl + '/latest',
      { params: { page, size } }
    );
  }

  searchRecipes(name: string = '',page: number = 0,size: number = 10,availableIngredientIds: number[] = [],mealTypeId?: number,dishTypeId?: number,
    dietTypeId?: number,allergenIds: number[] = [],minPreparationTime?: number, maxPreparationTime?: number,maxMissingIngredients?: number): Observable<PageResponse<Recipe>> {
    let params = new HttpParams()
      .set('name', name)
      .set('page', page)
      .set('size', size);

    availableIngredientIds.forEach(id => {
      params = params.append('availableIngredientIds', id);
    });

    allergenIds.forEach(id => {
      params = params.append('allergenIds', id);
    });

    if (mealTypeId != null) params = params.set('mealTypeId', mealTypeId);
    if (dishTypeId != null) params = params.set('dishTypeId', dishTypeId);
    if (dietTypeId != null) params = params.set('dietTypeId', dietTypeId);

    if (minPreparationTime != null) {
      params = params.set('minPreparationTime', minPreparationTime);
    }

    if (maxPreparationTime != null) {
      params = params.set('maxPreparationTime', maxPreparationTime);
    }

    if (maxMissingIngredients != null) {
      params = params.set('maxMissingIngredients', maxMissingIngredients);
    }

    return this.http.get<PageResponse<Recipe>>(this.apiUrl + '/search', { params });
  }

  searchByName(name: string, page: number = 0, size: number = 8): Observable<PageResponse<Recipe>> {
    return this.searchRecipes(name, page, size);
  }

  searchByAvailableIngredients(ingredientIds: number[], page: number = 0, size: number = 8): Observable<PageResponse<Recipe>> {
    return this.searchRecipes('', page, size, ingredientIds);
  }

}