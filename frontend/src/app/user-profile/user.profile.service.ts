import { Service, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { UpdateProfile, User } from './user.model';
import { Page, RecipeSummary } from './recipe-summary.model';
import { environment } from '../../env/environment';
import { AuthService } from '../auth/auth.service';

const API_URL = `${environment.apiHost}/api/users`;


@Service()
export class UserProfileService {
    private readonly http = inject(HttpClient);

    private readonly authService = inject(AuthService);

    // id prijavljenog korisnika, 0 ako niko nije prijavljen
    get myId(): number {
        return this.authService.session()?.id ?? 0;
    }
    private readonly myProfile = signal<User | null>(null);
    readonly profile = this.myProfile.asReadonly();

    getProfileById(id: number): Observable<User> {
        return this.http.get<User>(`${API_URL}/${id}`);
    }

    loadMyProfile(): Observable<User> {
        return this.getProfileById(this.myId).pipe(
            tap(user => this.myProfile.set(user))
        );
    }

    updateProfile(data: UpdateProfile): Observable<User> {
        return this.http.put<User>(`${API_URL}/${this.myId}`, data).pipe(
            tap(user => this.myProfile.set(user))
        );
    }
    uploadImage(file: File): Observable<User> {
        const formData = new FormData();
        formData.append('file', file);
        return this.http
            .post<User>(`${API_URL}/${this.myId}/profile-image`, formData)
            .pipe(tap(user => this.myProfile.set(user)));
    }

    // /api/... slike dolaze sa backenda, a /avatars/... su iz frontenda
    imageUrl(path: string): string {
        return path.startsWith('/api') ? `${environment.apiHost}${path}` : path;
    }
    getRecipesByUser(id: number, page: number, size: number): Observable<Page<RecipeSummary>> {
        return this.http.get<Page<RecipeSummary>>(`${API_URL}/${id}/recipes`, {
            params: { page, size },
        });
    }

    getMyFavorites(page: number, size: number): Observable<Page<RecipeSummary>> {
        return this.http.get<Page<RecipeSummary>>(`${API_URL}/${this.myId}/favorites`, {
            params: { page, size },
        });
    }
}