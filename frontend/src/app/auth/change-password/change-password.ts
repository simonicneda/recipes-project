import { Component, inject, signal } from '@angular/core';
import { FormField, form, pattern, required, validate } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { ChangePasswordData } from '../auth.model';
import { AuthService } from '../auth.service';

type ChangeState = 'idle' | 'saving' | 'success' | 'error';

@Component({
    selector: 'app-change-password',
    imports: [FormField, RouterLink],
    templateUrl: './change-password.html',
    styleUrl: './change-password.css',
})
export class ChangePassword {
    private readonly authService = inject(AuthService);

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

    protected readonly state = signal<ChangeState>('idle');

    protected submit(event: Event): void {
        event.preventDefault();
        this.form().markAsTouched();
        if (!this.form().valid() || this.state() === 'saving') {
            return;
        }

        this.state.set('saving');
        this.authService.changePassword(this.model()).subscribe({
            next: () => this.state.set('success'),
            error: () => this.state.set('error'),
        });
    }
}