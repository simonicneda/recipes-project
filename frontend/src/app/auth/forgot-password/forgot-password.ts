import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormField, email, form, required } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { ForgotPasswordData } from '../auth.model';
import { AuthService } from '../auth.service';

type ForgotState = 'idle' | 'sending' | 'sent' | 'error';

@Component({
    selector: 'app-forgot-password',
    imports: [FormField, RouterLink],
    templateUrl: './forgot-password.html',
    styleUrl: './forgot-password.css',
})
export class ForgotPassword {
    private readonly authService = inject(AuthService);

    private readonly model = signal<ForgotPasswordData>({ email: '' });

    protected readonly form = form(this.model, (path) => {
        required(path.email, { message: 'Unesi mejl.' });
        email(path.email, { message: 'Mejl nije ispravan.' });
    });

    protected readonly state = signal<ForgotState>('idle');
    protected readonly error = signal<string | null>(null);

    protected submit(event: Event): void {
        event.preventDefault();
        this.form().markAsTouched();
        if (!this.form().valid() || this.state() === 'sending') {
            return;
        }

        this.state.set('sending');
        this.error.set(null);

        this.authService.forgotPassword(this.model()).subscribe({
            next: () => this.state.set('sent'),
            error: (err: HttpErrorResponse) => {
                this.state.set('error');
                this.error.set(this.errorMessage(err.status));
            },
        });
    }

    private errorMessage(status: number): string {
        switch (status) {
            case 400:
                return 'Mejl nije ispravan.';
            case 0:
                return 'Server nije dostupan. Pokušaj ponovo kasnije.';
            default:
                return 'Slanje nije uspelo. Pokušaj ponovo.';
        }
    }
}