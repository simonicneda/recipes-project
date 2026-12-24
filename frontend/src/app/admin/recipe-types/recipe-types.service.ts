import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type RecipeTypeCategory = 'MEAL' | 'DISH' | 'DIET';

export interface RecipeType {
  id: number;
  name: string;
  category: RecipeTypeCategory;
}

@Injectable({
  providedIn: 'root'
})
export class RecipeTypesService {

  private readonly readUrl = '/api/catalog/recipe-types';
  private readonly adminUrl = '/api/admin/recipe-types';

  constructor(private http: HttpClient) {}

  getAll(): Observable<RecipeType[]> {
    return this.http.get<RecipeType[]>(this.readUrl);
  }

  create(
    name: string,
    category: RecipeTypeCategory
  ): Observable<RecipeType> {

    return this.http.post<RecipeType>(
      this.adminUrl,
      { name, category }
    );
  }

  update(id: number, name: string): Observable<RecipeType> {
    return this.http.put<RecipeType>(
      this.adminUrl + '/' + id,
      { name }
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(
      this.adminUrl + '/' + id
    );
  }
}
