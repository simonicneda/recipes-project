import { Component, signal } from '@angular/core';
import { FormField, form, required } from '@angular/forms/signals';
import { Credentials } from '../auth.model';

@Component({
    selector: 'app-login',
    imports: [FormField],
    templateUrl: './login.html',
    styleUrl: './login.css',
})
export class Login {
    private readonly model = signal<Credentials>({ username: '', password: '' });

    protected readonly form = form(this.model, (path) => {
        required(path.username, { message: 'Korisničko ime ili mejl je obavezan.' });
        required(path.password, { message: 'Lozinka je obavezna.' });
    });

    protected submit(event: Event): void {
        event.preventDefault();

        // slanje na bek dolazi u S1.3-T2
    }
}