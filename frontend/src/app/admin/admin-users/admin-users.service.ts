import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AdminUser {
    id: number;
    username: string;
    email: string;
    role: 'USER' | 'ADMIN';
    enabled: boolean;
}

@Injectable({
    providedIn: 'root'
})
export class AdminUsersService {

    private readonly http = inject(HttpClient);
    private readonly url = '/api/admin/users';

    getUsers(): Observable<AdminUser[]> {
        return this.http.get<AdminUser[]>(this.url);
    }
    assignAdminRole(id: number): Observable<AdminUser> {
        return this.http.put<AdminUser>(`${this.url}/${id}/role`, {});
    }
}