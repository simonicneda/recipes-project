import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../env/environment';
import { Credentials, Session } from './auth.model';

const STORAGE_KEY = 'session';

@Injectable({ providedIn: 'root' })
export class AuthService {
    private readonly http = inject(HttpClient);

    //ko je prijavlje 
    readonly session = signal<Session | null>(null);

    login(credentials: Credentials): Observable<Session> {
        return this.http.post<Session>(`${environment.apiHost}/api/auth/login`, credentials);
    }

    saveSession(session: Session): void {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
        this.session.set(session);
    }
}