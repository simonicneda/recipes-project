import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../auth.service';

type ActivationState = 'loading' | 'success' | 'expired' | 'invalid' | 'error';

const REDIRECT_SECONDS = 3;

@Component({
    selector: 'app-activate',
    imports: [RouterLink],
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

   
    ngOnInit(): void {
        const token = this.route.snapshot.queryParamMap.get('token');
       
        if (!token) {
            this.state.set('invalid');
            return;
        }
        this.authService.activate(token).subscribe({
            next: () => {
                this.state.set('success');
                this.redirectToLogin();
            },
            error: (err: HttpErrorResponse) => this.state.set(this.errorState(err.status)),
        });
    }

    private errorState(status: number): ActivationState {
        switch (status) {
            case 410:
                return 'expired';
            case 400:
                return 'invalid';
            default:
                return 'error';
        }
    }

    private redirectToLogin(): void {
        const timer = setTimeout(() => this.router.navigate(['/login']), REDIRECT_SECONDS * 1000);
        this.destroyRef.onDestroy(() => clearTimeout(timer));
    }
}