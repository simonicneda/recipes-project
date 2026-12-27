import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../auth.service';

type ActivationState = 'loading' | 'success' | 'error';

const REDIRECT_SECONDS = 3;

@Component({
    selector: 'app-activate',
    templateUrl: './activate.html',
    styleUrl: './activate.css',
})
export class Activate implements OnInit {
    private readonly route = inject(ActivatedRoute);
    private readonly router = inject(Router);
    private readonly authService = inject(AuthService);
    private readonly destroyRef = inject(DestroyRef);

    protected readonly state = signal<ActivationState>('loading');
    protected readonly redirectSeconds = REDIRECT_SECONDS;

    // token se šalje beku čim se stranica otvori
    ngOnInit(): void {
        const token = this.route.snapshot.queryParamMap.get('token') ?? '';
        this.authService.activate(token).subscribe({
            next: () => {
                this.state.set('success');
                this.redirectToLogin();
            },
            error: () => this.state.set('error'),
        });
    }

    private redirectToLogin(): void {
        const timer = setTimeout(() => this.router.navigate(['/login']), REDIRECT_SECONDS * 1000);
        this.destroyRef.onDestroy(() => clearTimeout(timer));
    }
}