import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { FormField, form, pattern, required, validate } from '@angular/forms/signals';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../auth.service';

type ResetState = 'idle' | 'saving' | 'success' | 'invalid' | 'expired' | 'error';

const REDIRECT_SECONDS = 3;

@Component({
    selector: 'app-reset-password',
    imports: [FormField, RouterLink],
    templateUrl: './reset-password.html',
    styleUrl: './reset-password.css',
})
export class ResetPassword {
    private readonly authService = inject(AuthService);
    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly destroyRef = inject(DestroyRef);

    protected readonly token = this.route.snapshot.queryParamMap.get('token');
    protected readonly redirectSeconds = REDIRECT_SECONDS;

    private readonly model = signal({
        newPassword: '',
        confirmPassword: '',
    });

    protected readonly form = form(this.model, (path) => {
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

    protected readonly state = signal<ResetState>(this.token ? 'idle' : 'invalid');
    protected readonly error = signal<string | null>(null);

    protected submit(event: Event): void {
        event.preventDefault();
        this.form().markAsTouched();
        if (!this.token || !this.form().valid() || this.state() === 'saving') {
            return;
        }

        this.state.set('saving');
        this.error.set(null);

        this.authService.resetPassword({ token: this.token, ...this.model() }).subscribe({
            next: () => {
                this.state.set('success');
                this.redirectToLogin();
            },
            error: (err: HttpErrorResponse) => {
                if (err.status === 400) {
                    this.state.set('invalid');
                } else if (err.status === 410) {
                    this.state.set('expired');
                } else {
                    this.state.set('error');
                    this.error.set(this.errorMessage(err.status));
                }
            },
        });
    }

    private redirectToLogin(): void {
        const timer = setTimeout(() => this.router.navigate(['/login']), REDIRECT_SECONDS * 1000);
        this.destroyRef.onDestroy(() => clearTimeout(timer));
    }

    private errorMessage(status: number): string {
        if (status === 0) {
            return 'Server nije dostupan. Pokušaj ponovo kasnije.';
        }
        return 'Lozinka nije promenjena. Pokušaj ponovo.';
    }
}