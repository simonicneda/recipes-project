import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, catchError, tap, throwError } from 'rxjs';
import { environment } from '../../env/environment';
import { ChangePasswordData, Credentials, ForgotPasswordData, RegisterData, ResetPasswordData, Session } from './auth.model';
const STORAGE_KEY = 'session';

@Injectable({ providedIn: 'root' })
export class AuthService {
    private readonly http = inject(HttpClient);
    private readonly router = inject(Router);

    // ko je prijavljen, null ako nije niko
    readonly session = signal<Session | null>(this.loadSession());

    login(credentials: Credentials): Observable<Session> {
        return this.http.post<Session>(`${environment.apiHost}/api/auth/login`, credentials);
    }

    register(data: RegisterData): Observable<void> {
        return this.http.post<void>(`${environment.apiHost}/api/auth/register`, data);
    }

    activate(token: string): Observable<void> {
        return this.http.post<void>(`${environment.apiHost}/api/auth/activate`, { token });
    }

    // trazi novi token, a ako ni refresh token vise ne vazi, odjavljuje korisnika
    refresh(refreshToken: string): Observable<Session> {
        return this.http
            .post<Session>(`${environment.apiHost}/api/auth/refresh`, { refreshToken })
            .pipe(
                tap((session) => this.saveSession(session)),
                catchError((error: HttpErrorResponse) => {
                    if (error.status === 401) {
                        this.logout();
                        this.router.navigate(['/login']);
                    }
                    return throwError(() => error);
                }),
            );
    }

    saveSession(session: Session): void {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
        this.session.set(session);
    }

    logout(): void {
        const refreshToken = this.session()?.refreshToken;
        // bek briše refresh token, a greška ne sprečava odjavu
        if (refreshToken) {
            this.http.post(`${environment.apiHost}/api/auth/logout`, { refreshToken }).subscribe({ error: () => { } });
        }
        localStorage.removeItem(STORAGE_KEY);
        this.session.set(null);
    }

    changePassword(data: ChangePasswordData): Observable<void> {
        const id = this.session()?.id;
        return this.http.put<void>(`${environment.apiHost}/api/users/${id}/password`, data);
    }
    forgotPassword(data: ForgotPasswordData): Observable<void> {
        return this.http.post<void>(`${environment.apiHost}/api/auth/forgot-password`, data);
    }
    resetPassword(data: ResetPasswordData): Observable<void> {
        return this.http.post<void>(`${environment.apiHost}/api/auth/reset-password`, data);
    }

    private loadSession(): Session | null {
        const saved = localStorage.getItem(STORAGE_KEY);
        if (!saved) {
            return null;
        }

        try {
            const session: Session = JSON.parse(saved);
            if (session.token && session.refreshToken && session.username && session.role) {
                return session;
            }
        } catch {
            // sacuvani tekst nije ispravan JSON
        }

        // neispravni podaci se brisu i korisnik se prijavljuje ponovo
        localStorage.removeItem(STORAGE_KEY);
        return null;
    }
}