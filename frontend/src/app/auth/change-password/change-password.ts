import { Component, signal } from '@angular/core';
import { FormField, form, pattern, required, validate } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { ChangePasswordData } from '../auth.model';

@Component({
    selector: 'app-change-password',
    imports: [FormField, RouterLink],
    templateUrl: './change-password.html',
    styleUrl: './change-password.css',
})
export class ChangePassword {
    private readonly model = signal<ChangePasswordData>({
        currentPassword: '',
        newPassword: '',
        confirmPassword: '',
    });

    
    protected readonly form = form(this.model, (path) => {
        required(path.currentPassword, { message: 'Unesi trenutnu lozinku.' });

        required(path.newPassword, { message: 'Nova lozinka je obavezna.' });
        pattern(path.newPassword, /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,}$/, {
            message: 'Lozinka mora imati bar 8 karaktera, malo i veliko slovo i cifru.',
        });

        required(path.confirmPassword, { message: 'Ponovi novu lozinku.' });
        validate(path.confirmPassword, ({ value, valueOf }) =>
            value() && value() !== valueOf(path.newPassword)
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
        // slanje beku se dodaje u S1.5-T2
    }
}