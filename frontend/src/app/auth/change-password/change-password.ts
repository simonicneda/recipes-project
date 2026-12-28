import { HttpErrorResponse } from '@angular/common/http';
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
        validate(path.newPassword, ({ value, valueOf }) =>
            value() && value() === valueOf(path.currentPassword)
                ? { kind: 'samePassword', message: 'Nova lozinka mora biti drugačija od trenutne.' }
                : null,
        );

        required(path.confirmPassword, { message: 'Ponovi novu lozinku.' });
        validate(path.confirmPassword, ({ value, valueOf }) =>
            value() && value() !== valueOf(path.newPassword)
                ? { kind: 'mismatch', message: 'Lozinke se ne poklapaju.' }
                : null,
        );
    });

    protected readonly state = signal<ChangeState>('idle');
    protected readonly error = signal<string | null>(null);
    protected readonly wrongCurrentPassword = signal(false);
    protected submit(event: Event): void {
        event.preventDefault();
        this.form().markAsTouched();
        if (!this.form().valid() || this.state() === 'saving') {
            return;
        }

        this.state.set('saving');
        this.error.set(null);
        this.wrongCurrentPassword.set(false);
        this.authService.changePassword(this.model()).subscribe({
            next: () => this.state.set('success'),
            error: (err: HttpErrorResponse) => {
                this.state.set('error');
                if (err.status === 400) {
                    this.wrongCurrentPassword.set(true);
                } else {
                    this.error.set(this.errorMessage(err.status));
                }
            },
        });
    }

    private errorMessage(status: number): string {
        switch (status) {
            case 401:
            case 403:
                return 'Sesija je istekla. Prijavi se ponovo.';
            case 0:
                return 'Server nije dostupan. Pokušaj ponovo kasnije.';
            default:
                return 'Lozinka nije promenjena. Pokušaj ponovo.';
        }
    }
}