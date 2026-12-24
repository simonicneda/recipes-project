import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface IngredientCategory {
  id: number;
  name: string;
}

@Injectable({
  providedIn: 'root'
})
export class IngredientCategoriesService {

  private readonly readUrl =
    '/api/catalog/ingredient-categories';

  private readonly adminUrl =
    '/api/admin/ingredient-categories';

  constructor(private http: HttpClient) {}

  getAll(): Observable<IngredientCategory[]> {
    return this.http.get<IngredientCategory[]>(
      this.readUrl
    );
  }

  create(name: string): Observable<IngredientCategory> {
    return this.http.post<IngredientCategory>(
      this.adminUrl,
      { name }
    );
  }

  update(
    id: number,
    name: string
  ): Observable<IngredientCategory> {

    return this.http.put<IngredientCategory>(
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
