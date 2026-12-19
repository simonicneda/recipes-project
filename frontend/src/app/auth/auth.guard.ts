import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

//pusta samo prijavljenog korisnika, druge vodi na prijavu
export const authGuard: CanActivateFn = () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    if (authService.session()) {
        return true;
    }
    return router.createUrlTree(['/login']);
};