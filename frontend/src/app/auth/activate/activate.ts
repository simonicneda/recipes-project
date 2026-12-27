import { Component, inject, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../auth.service';

type ActivationState = 'loading' | 'success' | 'error';

@Component({
    selector: 'app-activate',
    templateUrl: './activate.html',
    styleUrl: './activate.css',
})
export class Activate implements OnInit {
    private readonly route = inject(ActivatedRoute);
    private readonly authService = inject(AuthService);

    protected readonly state = signal<ActivationState>('loading');

    ngOnInit(): void {
        const token = this.route.snapshot.queryParamMap.get('token') ?? '';
        this.authService.activate(token).subscribe({
            next: () => this.state.set('success'),
            error: () => this.state.set('error'),
        });
    }
}