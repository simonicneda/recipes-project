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
    readonly session = signal<Session | null>(this.loadSession());

    login(credentials: Credentials): Observable<Session> {
        return this.http.post<Session>(`${environment.apiHost}/api/auth/login`, credentials);
    }

    saveSession(session: Session): void {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(session));
        this.session.set(session);
    }
    logout(): void {
        localStorage.removeItem(STORAGE_KEY);
        this.session.set(null);
    }

    //ovo cita kada se aplikacija pokrene
    private loadSession(): Session | null {
        const saved = localStorage.getItem(STORAGE_KEY);
        if (!saved) {
            return null;
        }

        try {
            const session: Session = JSON.parse(saved);
            if (session.token && session.username && session.role) {
                return session;
            }
        } catch {
            // sacuvani tekst nije ispravan JSON
        }

        // neispravni podaci se brisu, korisnik se prijavljuje ponovo
        localStorage.removeItem(STORAGE_KEY);
        return null;
    }
}