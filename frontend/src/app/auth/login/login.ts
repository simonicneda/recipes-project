import { Component, inject, signal } from '@angular/core';
import { FormField, form, required } from '@angular/forms/signals';
import { Credentials } from '../auth.model';
import { AuthService } from '../auth.service';

@Component({
    selector: 'app-login',
    imports: [FormField],
    templateUrl: './login.html',
    styleUrl: './login.css',
})
export class Login {
    private readonly authService = inject(AuthService);

    private readonly model = signal<Credentials>({ username: '', password: '' });

    protected readonly form = form(this.model, (path) => {
        required(path.username, { message: 'Korisničko ime ili mejl je obavezan.' });
        required(path.password, { message: 'Lozinka je obavezna.' });
    });

    // true dok čekamo odgovor beka
    protected readonly pending = signal(false);

    protected submit(event: Event): void {
        event.preventDefault();
        this.pending.set(true);

        this.authService.login(this.model()).subscribe({
            next: (session) => {
                this.authService.saveSession(session);
                this.pending.set(false);
            },
            error: () => {
                // poruke o greškama dolaze u S1.3-T3
                this.pending.set(false);
            },
        });
    }
}