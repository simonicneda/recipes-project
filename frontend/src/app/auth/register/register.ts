import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormField, email, form, maxLength, minLength, pattern, required, validate, validateHttp } from '@angular/forms/signals';
import { RouterLink } from '@angular/router';
import { environment } from '../../../env/environment';
import { Availability, RegisterData } from '../auth.model';
import { AuthService } from '../auth.service';

const CHECK_FAILED = 'checkFailed';

@Component({
    selector: 'app-register',
    imports: [FormField, RouterLink],
    templateUrl: './register.html',
    styleUrl: './register.css',
})
export class Register {
    private readonly authService = inject(AuthService);
    private readonly availabilityUrl = `${environment.apiHost}/api/auth/availability`;

    private readonly model = signal<RegisterData>({
        username: '',
        email: '',
        password: '',
        confirmPassword: '',
    });

    protected readonly form = form(this.model, (path) => {
        required(path.username, { message: 'Korisničko ime je obavezno.' });
        minLength(path.username, 3, { message: 'Korisničko ime mora imati bar 3 karaktera.' });
        maxLength(path.username, 30, { message: 'Korisničko ime može imati najviše 30 karaktera.' });
        pattern(path.username, /^[a-zA-Z0-9_]*$/, { message: 'Dozvoljena su samo slova, brojevi i _.' });

        validateHttp(path.username, {
            request: ({ value }) => ({ url: this.availabilityUrl, params: { username: value() } }),
            debounce: 400,
            onSuccess: (result: Availability) =>
                result.usernameTaken ? { kind: 'taken', message: 'Korisničko ime je zauzeto.' } : null,
            onError: () => ({ kind: CHECK_FAILED, message: 'Nije moguće proveriti ime, proverava se pri slanju.' }),
        });

        required(path.email, { message: 'Mejl je obavezan.' });
        email(path.email, { message: 'Mejl nije ispravan.' });
        validateHttp(path.email, {
            request: ({ value }) => ({ url: this.availabilityUrl, params: { email: value() } }),
            debounce: 400,
            onSuccess: (result: Availability) =>
                result.emailTaken ? { kind: 'taken', message: 'Mejl je već registrovan.' } : null,
            onError: () => ({ kind: CHECK_FAILED, message: 'Nije moguće proveriti mejl, proverava se pri slanju.' }),
        });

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

    protected readonly saving = signal(false);
    protected readonly error = signal<string | null>(null);
    protected readonly registeredEmail = signal<string | null>(null);

    protected isWarning(kind: string): boolean {
        return kind === CHECK_FAILED;
    }

    protected submit(event: Event): void {
        event.preventDefault();
        this.form().markAsTouched();
        const blocking = this.form().errorSummary().filter((error) => error.kind !== CHECK_FAILED);
        if (blocking.length > 0 || this.form().pending() || this.saving()) {
            return;
        }

        this.saving.set(true);
        this.error.set(null);
        this.authService.register(this.model()).subscribe({
            next: () => {
                this.saving.set(false);
                this.registeredEmail.set(this.model().email.trim());
            },
            error: (err: HttpErrorResponse) => {
                this.saving.set(false);
                this.error.set(this.errorMessage(err.status));
            },
        });
    }

    private errorMessage(status: number): string {
        switch (status) {
            case 409:
                return 'Korisničko ime ili mejl je već zauzet.';
            case 400:
                return 'Podaci nisu ispravni. Proveri polja i pokušaj ponovo.';
            case 0:
                return 'Server nije dostupan. Pokušaj ponovo kasnije.';
            default:
                return 'Registracija nije uspela. Pokušaj ponovo.';
        }
    }
}