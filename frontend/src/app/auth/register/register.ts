import { Component, signal } from '@angular/core';
import { FormField, email, form, maxLength, minLength, pattern, required, validate } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { RegisterData } from '../auth.model';

@Component({
    selector: 'app-register',
    imports: [FormField, RouterLink],
    templateUrl: './register.html',
    styleUrl: './register.css',
})
export class Register {
    private readonly model = signal<RegisterData>({
        username: '',
        email: '',
        password: '',
        confirmPassword: '',
    });

    // ista pravila kao RegisterDTO na beku
    protected readonly form = form(this.model, (path) => {
        required(path.username, { message: 'Korisničko ime je obavezno.' });
        minLength(path.username, 3, { message: 'Korisničko ime mora imati bar 3 karaktera.' });
        maxLength(path.username, 30, { message: 'Korisničko ime može imati najviše 30 karaktera.' });
        pattern(path.username, /^[a-zA-Z0-9_]*$/, { message: 'Dozvoljena su samo slova, brojevi i _.' });

        required(path.email, { message: 'Mejl je obavezan.' });
        email(path.email, { message: 'Mejl nije ispravan.' });

        required(path.password, { message: 'Lozinka je obavezna.' });
        pattern(path.password, /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/, {
            message: 'Lozinka mora imati bar 8 karaktera, malo i veliko slovo i cifru.',
        });

        required(path.confirmPassword, { message: 'Ponovi lozinku.' });
        // poredi se sa vrednošću drugog polja
        validate(path.confirmPassword, ({ value, valueOf }) =>
            value() && value() !== valueOf(path.password)
                ? { kind: 'mismatch', message: 'Lozinke se ne poklapaju.' }
                : null,
        );
    });

    protected submit(event: Event): void {
        event.preventDefault();
        // prikazuje greške i za polja koja korisnik nije dirao
        this.form().markAsTouched();
        if (!this.form().valid()) {
            return;
        }
        // slanje beku dodajem u S1.1-T3
    }
}