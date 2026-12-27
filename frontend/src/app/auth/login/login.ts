import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormField, form, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { Credentials } from '../auth.model';
import { AuthService } from '../auth.service';

@Component({
    selector: 'app-login',
    imports: [FormField,RouterLink],
    templateUrl: './login.html',
    styleUrl: './login.css',
})
export class Login {
    private readonly authService = inject(AuthService);
    private readonly router = inject(Router);

    private readonly model = signal<Credentials>({ username: '', password: '' });

    protected readonly form = form(this.model, (path) => {
        required(path.username, { message: 'Korisničko ime ili mejl je obavezan.' });
        required(path.password, { message: 'Lozinka je obavezna.' });
    });

    // true dok cekamo odgovor beka
    protected readonly pending = signal(false);
    protected readonly error = signal<string | null>(null);

    protected submit(event: Event): void {
        event.preventDefault();
        this.pending.set(true);
        this.error.set(null);

        this.authService.login(this.model()).subscribe({
            next: (session) => {
                this.authService.saveSession(session);
                this.router.navigate(['/']);
            },
            error: (err: HttpErrorResponse) => {
                this.error.set(this.errorMessage(err.status));
                this.pending.set(false);
            },
        });
    }

    private errorMessage(status: number): string {
        switch (status) {
            case 401:
                return 'Pogrešno korisničko ime ili lozinka.';
            case 403:
                return 'Nalog nije aktiviran. Potvrdi ga preko linka iz mejla.';
            case 0:
                return 'Server nije dostupan. Pokušaj ponovo kasnije.';
            default:
                return 'Prijava nije uspela. Pokušaj ponovo.';
        }
    }
}