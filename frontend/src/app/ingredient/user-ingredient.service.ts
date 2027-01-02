import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AddUserIngredient, UserIngredient } from './user-ingredient';

@Injectable({
  providedIn: 'root'
})
export class UserIngredientService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/user-ingredients';

  getUserIngredients(userId: number): Observable<UserIngredient[]> {
    return this.http.get<UserIngredient[]>(this.apiUrl, {
      params: { userId: userId }
    });
  }

  addUserIngredient(dto: AddUserIngredient): Observable<UserIngredient> {
    return this.http.post<UserIngredient>(this.apiUrl, dto);
  }

  deleteUserIngredient(userId: number, id: number): Observable<void> {
    return this.http.delete<void>(this.apiUrl+'/'+id, {params: { userId }});
  }
}