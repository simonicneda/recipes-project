import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../env/environment';

@Injectable({
    providedIn: 'root',
})
export class FavoriteService {
    private readonly http = inject(HttpClient);
    private readonly apiUrl = `${environment.apiHost}/api/recipes`;

    isFavorite(recipeId: number): Observable<{ favorite: boolean }> {
        return this.http.get<{ favorite: boolean }>(`${this.apiUrl}/${recipeId}/favorite`);
    }

    addFavorite(recipeId: number): Observable<void> {
        return this.http.put<void>(`${this.apiUrl}/${recipeId}/favorite`, null);
    }

    removeFavorite(recipeId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${recipeId}/favorite`);
    }
}